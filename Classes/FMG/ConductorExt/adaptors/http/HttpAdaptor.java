package FMG.ConductorExt.adaptors.http;

import java.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public abstract class HttpAdaptor extends Adaptor {

   protected DataAccessPointer currentPos = new DataAccessPointer(); 

   protected Vector headers = new Vector();

   protected Line firstLine;

   protected class Line {
      protected DataAccessPointer preP;
      protected DataAccessPointer postP = new DataAccessPointer();
      protected int len;
      protected byte[] bytes;

      Line(DataAccessPointer startPointer) throws AsyncEventException {
         super();
         try {
            // insert boundary markers
            preP = startPointer;
            preP.insertPointer(postP);

            // move postP to end of line
            len = findEndOfLine(postP);
         } catch (AsyncEventException e) {
            postP.removeSelf();
            throw e;
         }
      }

      // This is a kludge!  Due to a bug, subclasses, can't refer to "window".
      protected AdaptorWindow getWindow() {
         return window;
      }
      
      // returns distance moved
      protected int findEndOfLine(DataAccessPointer p)
                                              throws AsyncEventException {
         int len = p.movePastByte((byte) '\n');
         if (len == -1) {
            // oops, no more end of lines in the window
            window.expand('\n');   // expand window to at least eol

            // this time, success is guaranteed
            len = p.movePastByte((byte) '\n');
            if (len == -1) {
               throw new RuntimeException("This shouldn't happen!");
            }
         }

         return len;
      }
      
      DataAccessPointer getPrePointer() {
         return preP;
      }

      DataAccessPointer getPostPointer() {
         return postP;
      }

      // for use when len is not yet valid
      boolean isEmptyLine(int prelimLen) {
         // empty header line is only \r\n or \n
         return (((prelimLen==1) && (preP.getByte(0) == '\n')) ||
                 ((prelimLen==2) && (preP.getByte(0) == '\r') &&
                                    (preP.getByte(1) == '\n')));
      }
      
      boolean isEmptyLine() {
         // empty header line is only \r\n or \n
         return (((len==1) && (preP.getByte(0) == '\n')) ||
                 ((len==2) && (preP.getByte(0) == '\r') &&
                              (preP.getByte(1) == '\n')));
      }
      
// TODO: what happens if someone modifies the data stream?  Shouldn't we
//       invalidate this (and any other) caches?
      protected byte[] getBytes() {
         if (bytes == null) {
            bytes = new byte[len];
            preP.getBytes(bytes, 0, 0, len);
         }
         return bytes;
      }

      void cacheSelf() {
         getBytes();
      }

      protected void invalidateCache() {
         bytes = null;
         len = preP.distanceTo(postP, Direction.up);
      }
   }  

   private class HeaderLine extends Line {
      private String name;
      private String value;

      private int colonPos;

      HeaderLine(DataAccessPointer startPointer) throws AsyncEventException {
         super(startPointer);

         setColonPos();
      }

      private void setColonPos() {
         colonPos = preP.distanceTo((byte) ':');
         if (colonPos >= len) {   // be sure it's within this header
            colonPos = -1;
         }
      }

      // returns distance moved
      protected int findEndOfLine(DataAccessPointer p) 
                                               throws AsyncEventException {
         // the following line is a hack! (I should have direct access)
         AdaptorWindow window = getWindow();

         int dist = 0;

         do {
            dist += super.findEndOfLine(p);

            // disallow continuation on empty lines
            if (isEmptyLine(dist)) {
               return dist;
            }

            // make sure there's at least 1 byte available
            if (window.countRemaining(p) < 1) {
               window.expand(1);
            }
         } while (Bytes.isWhitespace(p.getByte(0))); // handle continuation

         return dist;
      }

      String getName() {
         if (name == null) {
            if (colonPos != -1) {
               byte[] nameBytes = new byte[colonPos];
               preP.getBytes(nameBytes, 0, 0, colonPos);
               name = new String(nameBytes);
            } else {
               name = "";
            }
         }
         return name;
      }

      String getValue() {
         if (value == null) {
            if (colonPos != -1) {
               int valueLen = len - colonPos - 1;
               byte[] valueBytes = new byte[valueLen];
               preP.getBytes(valueBytes, 0, colonPos+1, valueLen);

               // forget about \n or \r\n
               if (valueBytes[valueLen-1]=='\n') {
                  valueLen--;
               }
               if (valueBytes[valueLen-1]=='\r') {
                  valueLen--;
               }

               // forget about leading white space
               int valueStart=0;
               while ((valueBytes[valueStart] == ' ') || 
                      (valueBytes[valueStart] == '\t')) {
                  valueStart++;
                  valueLen--;
               }

               value = new String(valueBytes, valueStart, valueLen);
            } else {
               value = "";
            }
         }
         return value;
      }

      void cacheSelf() {
         getName();
         getValue();
      }

      void replaceValue(String newValue) {
         if (colonPos == -1) {
            throw new RuntimeException("This shouldn't happen");
         }
         int dataLen = len - (preP.getByte(len - 2) == '\r' ? 2 : 1);
         byte[] buf = newValue.getBytes();

         invalidateCache();

         preP.replaceBytes(buf, 0, buf.length, 
                           colonPos+1, dataLen-colonPos-1);
      }

      void deleteProp() {
         byte[] buf = new byte[0];
         invalidateCache();
         preP.replaceBytes(buf, 0, 0, 0, len);
      }

      protected void invalidateCache() {
         super.invalidateCache();
         name = null;
         value = null;
         setColonPos();
      }
   }

   public HttpAdaptor(AdaptorWindow window) {
      super(window);
   }

   protected abstract DataAccessPointer readFirstLine(
             DataAccessPointer endOfPrevious) throws AsyncEventException;

   // currentPos now points the the spot after the last \n or \r\n
   protected void readHeaders() throws AsyncEventException {
      headers.removeAllElements();

      DataAccessPointer endOfPrevious = new DataAccessPointer();
      currentPos.insertPointer(endOfPrevious);

      try {
         endOfPrevious = readFirstLine(endOfPrevious);
      } catch (AsyncEventException e) {
         endOfPrevious.removeSelf();
         throw e;
      }

      try {
         // get headers
         while (true) {
            HeaderLine header = new HeaderLine(endOfPrevious);
            endOfPrevious = header.getPostPointer();

            headers.addElement(header);

            if (header.isEmptyLine()) {
               break;
            }
//Debug.println(this + ": Got header: " + header.getName());
         }

         currentPos.removeSelf();
         endOfPrevious.insertPointer(currentPos);
      } catch (AsyncEventException e) {
         cleanupPointers();
         throw e;
      }
   }

   // remember the values of all the headers so when we write them out,
   // we'll still know the values
   protected void rememberHeaders() {
      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         ((HeaderLine) e.nextElement()).cacheSelf();
      }
      firstLine.cacheSelf();
   }

   protected void writeHeaders() {
      DataAccessPointer endOfHeaders = firstLine.getPostPointer();

      // pull up all pre-pointers
      firstLine.getPrePointer().removeSelf();
      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         HeaderLine h = (HeaderLine) e.nextElement();
         h.getPrePointer().removeSelf();
         endOfHeaders = h.getPostPointer();
      }
      
      // advance the window to the end pointer and pull it up too
      window.contract(endOfHeaders);
      endOfHeaders.removeSelf();
   }

   protected void cleanupPointers() {
      DataAccessPointer endOfHeaders = firstLine.getPostPointer();

      // pull up all pre-pointers
      firstLine.getPrePointer().removeSelf();
      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         HeaderLine h = (HeaderLine) e.nextElement();
         h.getPrePointer().removeSelf();
         endOfHeaders = h.getPostPointer();
      }
      
      // pull out last post-pointer
      endOfHeaders.removeSelf();
   }

// ensure that all of the listed lines are in the same semantic segment
   private void createSemanticSegment(Vector lines) {
      // find the first and last pointers
      DataAccessPointer firstPointer = null;
      DataAccessPointer lastPointer = null;
      int firstPos = Integer.MAX_VALUE;
      int lastPos = Integer.MIN_VALUE;
      for (int i=0; i<lines.size(); i++) {
         Line l = ((Line) lines.elementAt(i));
         int pos = window.getPosition(l.getPrePointer());
         if (pos < firstPos) {
            firstPos = pos;
            firstPointer = l.getPrePointer();
         }
         pos = window.getPosition(l.getPostPointer());
         if (pos > lastPos) {
            lastPos = pos;
            lastPointer = l.getPostPointer();
         }
      }

      // create a block mod pointer and move it from the first to the last
      BlockModPointer p = new BlockModPointer();
      firstPointer.insertPointer(p);
      p.blockModStart();
      p.advance(p.distanceTo(lastPointer));
      p.blockModEnd();
      p.removeSelf();
   }

   protected Enumeration getHeaderNames() {
      int numHeaders = headers.size() - 1; // all except the last (empty) one
      Vector names = new Vector(numHeaders);

      for (int i=0; i<numHeaders; i++) {
         names.addElement(((HeaderLine) headers.elementAt(i)).getName());
      }
      return names.elements();
   }

   protected String getHeaderValue(String name) {
      StringBuffer result = new StringBuffer();
      boolean resultFound = false;

      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         HeaderLine h = (HeaderLine) e.nextElement();
         if (h.getName().equalsIgnoreCase(name)) {
            if (resultFound) {
               result.append(',');
            }
            result.append(h.getValue());
            resultFound=true;
         }
      }

      if (resultFound) {
         return result.toString();
      } else {
         return null;
      }
   }

   // this func can only be used in between readHeaders() and writeHeaders()
   protected boolean replaceHeaderValue(String name, String newValue) {
      Vector headersModified = new Vector();

      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         HeaderLine h = (HeaderLine) e.nextElement();
         if (h.getName().equalsIgnoreCase(name)) {
            if (headersModified.size() == 0) {
               h.replaceValue(newValue);
            } else {
               h.deleteProp();
            }
            headersModified.addElement(h);
         }
      }

      if (headersModified.size() > 1) {
         /*
          * When modifying a prop that has been spefied using multiple
          * entries for the same name, we really should make a semantic
          * segment around them (or around all the headers if needed
          */
         createSemanticSegment(headersModified);
      }
      return (headersModified.size() != 0);
   }

   protected boolean deleteHeader(String name) {
      Vector headersRemoved = new Vector();

      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         HeaderLine h = (HeaderLine) e.nextElement();
         if (h.getName().equalsIgnoreCase(name)) {
            h.deleteProp();
            headersRemoved.addElement(h);
         }
      }

      if (headersRemoved.size() > 1) {
         /*
          * When modifying a prop that has been spefied using multiple
          * entries for the same name, we really should make a semantic
          * segment around them (or around all the headers if needed
          */
         createSemanticSegment(headersRemoved);
      }
      return (headersRemoved.size() != 0);
   }

   protected abstract void handleHttpFlow();

   public void handleFlow() {
      window.insertPointer(currentPos);
      handleHttpFlow();
      currentPos.removeSelf();
   }

}
