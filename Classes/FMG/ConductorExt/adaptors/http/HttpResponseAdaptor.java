package FMG.Conductor.extensions.adaptors.http;

import java.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Direction;

// TODO: when AsyncEventException is thrown, either make it possible to 
//       restart, make it possible to clean up (any pointers that are left 
//       behind), or clean up automatically

public abstract class HttpResponseAdaptor extends Adaptor {

   // valid only after a call to readHeaders() and before a call to 
   // writeHeaders()
   protected DataAccessPointer endOfHeaders = null;

   private Vector headers = new Vector();

   // valid only after a call to readHeaders() and before a call to 
   // writeHeaders()
   protected StatusLine statusLine;

   private class Line {
      protected DataAccessPointer preP;
      protected DataAccessPointer postP;
      protected int len;
      protected byte[] bytes;

      Line(DataAccessPointer preP, DataAccessPointer postP) {
         this.preP = preP;
         this.postP = postP;

         len = preP.distanceTo(postP, Direction.up);
      }

      DataAccessPointer getPrePointer() {
         return preP;
      }

      DataAccessPointer getPostPointer() {
         return postP;
      }

      boolean isEmptyLine() {
         // empty header line is only \r\n or \n
         return (((len==1) && (preP.getByte(0) == '\n')) ||
                 ((len==2) && (preP.getByte(0) == '\r') && 
                              (preP.getByte(1) == '\n')));
      }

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
   }

   private class StatusLine extends Line {

      private String version;
      private byte[] code;
      private String reason;

      StatusLine(DataAccessPointer preP, DataAccessPointer postP) {
         super(preP, postP);
      }

      public String getVersion() {
         if (version == null) {
            byte[] buf = getBytes();
            int firstSpace = 0;
            while ((buf[firstSpace]!=' ') && (buf[firstSpace]!='\t')) {
               firstSpace++;
            }

            version = new String(buf, 0, firstSpace);
         }
         return version;
      }

      public byte[] getCode() {
         if (code == null) {
            byte[] buf = getBytes();
            int firstByte = 0;
            // find first space
            while ((buf[firstByte]!=' ') && (buf[firstByte]!='\t')) {
               firstByte++;
            }
            // find end of spaces
            while ((buf[firstByte]==' ') || (buf[firstByte]=='\t')) {
               firstByte++;
            }

            code = new byte[3];
            code[0]=buf[firstByte];
            code[1]=buf[firstByte+1];
            code[2]=buf[firstByte+2];
         }
         return code;
      }

      public String getReason() {
         if (reason == null) {
            byte[] buf = getBytes();
            int firstByte = 0;
            // find first space
            while ((buf[firstByte]!=' ') && (buf[firstByte]!='\t')) {
               firstByte++;
            }
            // find end of first spaces
            while ((buf[firstByte]==' ') || (buf[firstByte]=='\t')) {
               firstByte++;
            }
            // find second space
            while ((buf[firstByte]!=' ') && (buf[firstByte]!='\t')) {
               firstByte++;
            }
            // find end of second space
            while ((buf[firstByte]==' ') || (buf[firstByte]=='\t')) {
               firstByte++;
            }

            reason = new String(buf, firstByte, len - firstByte);
         }
         return reason;
      }

      void cacheSelf() {
         getVersion();
         getCode();
         getReason();
      }
   }

   private class HeaderLine extends Line {
      private String name;
      private String value;

      private int colonPos;

      HeaderLine(DataAccessPointer preP, DataAccessPointer postP) {
         super(preP, postP);

         colonPos = preP.distanceTo((byte) ':');
         if (colonPos >= len) {   // be sure it's within this header
            colonPos = -1;
         }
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
         preP.replaceBytes(buf, 0, buf.length, colonPos+1, dataLen-colonPos-1);
      }

      void deleteProp() {
         byte[] buf = new byte[0];
         preP.replaceBytes(buf, 0, 0, 0, len);
      }
   }

   public HttpResponseAdaptor(AdaptorWindow window) {
      super(window);
   }

   private boolean isWhitespace(byte b) {
      return ((b == ' ') || (b == '\t'));
   }

   private DataAccessPointer delimitLine(DataAccessPointer startP) 
                                               throws AsyncEventException {
      DataAccessPointer p = new DataAccessPointer();
      startP.insertPointer(p);

      do {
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
         // make sure there's at least 1 byte so we can check for continuation
         if (window.countRemaining(p) < 1) {
            window.expand(1);
         }
      } while (isWhitespace(p.getByte(0))); // handle continuation

      return p;
   }

   // endOfHeaders is now valid and points the the spot after the last
   // \n or \r\n
   protected void readHeaders() throws AsyncEventException {
      endOfHeaders = new DataAccessPointer();
      window.insertPointer(endOfHeaders);

      // get status line
      statusLine = new StatusLine(endOfHeaders, delimitLine(endOfHeaders));
      endOfHeaders = statusLine.getPostPointer();

      // get headers
      while (true) {
         HeaderLine header = new HeaderLine(endOfHeaders, 
                                            delimitLine(endOfHeaders));
         endOfHeaders = header.getPostPointer();

         headers.addElement(header);

         if (header.isEmptyLine()) {
            break;
         }
      }
   }

   // remember the values of all the headers so when we write them out,
   // we'll still know the values
   protected void rememberHeaders() {
      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         ((HeaderLine) e.nextElement()).cacheSelf();
      }
      statusLine.cacheSelf();
   }

   // endOfHeaders is no longer valid
   protected void writeHeaders() {
      // pull up all pre-pointers
      statusLine.getPrePointer().removeSelf();
      Enumeration e = headers.elements();
      while (e.hasMoreElements()) {
         ((HeaderLine) e.nextElement()).getPrePointer().removeSelf();
      }
      
      // advance to end pointer and pull it up too
      window.contract(endOfHeaders);
      endOfHeaders.removeSelf();
      endOfHeaders = null;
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
         if (h.getName().equals(name)) {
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
         if (h.getName().equals(name)) {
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
         if (h.getName().equals(name)) {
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
}
