package FMG.ConductorExt.adaptors;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public abstract class ProtocolAdaptor extends Adaptor {

   protected DataAccessPointer currentPos = new DataAccessPointer();

   protected class Line {
      protected DataAccessPointer preP;
      protected DataAccessPointer postP = new DataAccessPointer();
      protected int len;
      protected byte[] bytes;

      public Line(DataAccessPointer startPointer) throws AsyncEventException {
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

      public DataAccessPointer getPrePointer() {
         return preP;
      }
      
      public DataAccessPointer getPostPointer() {
         return postP;
      }
      
      // for use when len is not yet valid
      protected boolean isEmptyLine(int prelimLen) {
         // empty header line is only \r\n or \n
         return (((prelimLen==1) && (preP.getByte(0) == '\n')) ||
                 ((prelimLen==2) && (preP.getByte(0) == '\r') &&
                                    (preP.getByte(1) == '\n')));
      }
      
      public boolean isEmptyLine() {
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

      protected void replaceBytes(byte[] newBytes) {
         preP.replaceBytes(newBytes, 0, newBytes.length, postP);
         invalidateCache();
      }

      // force the entire command to be a semantic segment
      public void makeSegment() {
         replaceBytes(getBytes());
      }

      public void cacheSelf() {
         getBytes();
      }
      
      protected void invalidateCache() {
         bytes = null;
         len = preP.distanceTo(postP, Direction.up);
      }

      public String toString() {
         return Debug.printableString(bytes, 0, bytes.length);
      }

      public int length() {
         return len;
      }
   }  

   protected class ElementalLine extends Line {
      int numElements = -1;

      public ElementalLine(DataAccessPointer startPointer) 
                                             throws AsyncEventException {
         super(startPointer);
      }

      protected int getNumElements() {
         if (numElements == -1) {
            byte[] buf = getBytes();

            numElements = 0;
            int pos = Bytes.findNonWhitespace(buf, 0);
            while (pos != -1) {
               numElements++;
               pos = Bytes.findNonWhitespace(buf, 
                  Bytes.findWhitespace(buf, pos));
            }
         }

         return numElements;
      }

      protected String getElement(int elemNum) {
         byte[] buf = getBytes();
         int startPos = Bytes.findNonWhitespace(buf, 0);

         for (int i=0; i < elemNum; i++) {
            startPos = Bytes.findNonWhitespace(buf,
                                Bytes.findWhitespace(buf, startPos));
            if (startPos == -1) {
               throw new RuntimeException("Case not handled");
            }
         }

         int endPos = Bytes.findWhitespace(buf, startPos) - 1;
         if (endPos < 0) { // last arg?
            endPos = buf.length - 3;  // chop off /r/n
         }

         return new String(buf, startPos, endPos - startPos + 1);
      }

      protected void replaceElement(int elemNum, byte[] newBytes) {
         byte[] buf = getBytes();
         int startPos = Bytes.findNonWhitespace(buf, 0);

         for (int i=0; i < elemNum; i++) {
            startPos = Bytes.findNonWhitespace(buf,
                                Bytes.findWhitespace(buf, startPos));
            if (startPos == -1) {
               throw new RuntimeException("Case not handled");
            }
         }

         int endPos = Bytes.findWhitespace(buf, startPos) - 1;
         if (endPos < 0) { // last arg?
            endPos = buf.length - 3;  // chop off /r/n
         }

         preP.replaceBytes(newBytes, 0, newBytes.length, 
                           startPos, endPos - startPos + 1);
         invalidateCache();
      }

      protected void invalidateCache() {
         super.invalidateCache();
         numElements = -1;
      }
   }

   public ProtocolAdaptor(AdaptorWindow window) {
      super(window);
   }

   public void handleFlow() {
      window.insertPointer(currentPos);
      handleProtocol();
      currentPos.removeSelf();
   }

   protected abstract void handleProtocol();

}
