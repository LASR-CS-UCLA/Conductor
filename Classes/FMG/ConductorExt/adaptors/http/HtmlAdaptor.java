package FMG.ConductorExt.adaptors.http;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Bytes;

public class HtmlAdaptor extends HttpResponseAdaptor {

   protected class TagParser {
      private DataAccessPointer p;
      private byte[] bytes;
      String name;

      protected TagParser() {
      }

      protected TagParser(DataAccessPointer p) {
         this();
         setTagStart(p);
      }

      // reset any cached info and parse at the given position
      protected void setTagStart(DataAccessPointer p) {
         this.p = p;
         getBytes();
         name = null;
      }

      protected String getName() {
         if (name == null) {
            // name len is same as position of first space
            int nameLen = Bytes.findWhitespace(bytes, 0);

            if (nameLen == -1) {  // no spaces => no attributes
               nameLen = bytes.length;
            }

            name = new String(bytes, 0, nameLen);
         }

         return name;
      }

      private void getBytes() {
         int len = p.distanceTo((byte) '>');
         bytes = new byte[len-1];
         p.getBytes(bytes, 0, 1, len-1);
      }
   }

   public HtmlAdaptor(AdaptorWindow window) {
      super(window);
   }

   /*
    * advances to before the next tag
    */
   protected final int advanceToTag(DataAccessPointer p, int maxLen) 
                                                throws AsyncEventException {
      int distanceTraveled = 0;
      int available = window.countRemaining(p);

      while (true) {
         int distToLT = p.distanceTo((byte) '<');

         if (distToLT == -1) {   // it's not in the window
            if (available < maxLen - distanceTraveled) {  // keep looking
               p.advance(available);
               distanceTraveled += available;
               available = window.expand();
            } else {        // didn't find it within the specified distance
               p.advance(maxLen - distanceTraveled);
               return maxLen;            
            }
         } else if (distToLT > maxLen - distanceTraveled) {
            // didn't find it within maxLen
            p.advance(maxLen - distanceTraveled);
            return maxLen;
         } else {
            // found it
            p.advance(distToLT);
            distanceTraveled += distToLT;
            break;
         }
      }

      // get the end marker in the window
      // HACK: assume it's within the length of the document
      if (p.distanceTo((byte) '>') == -1) {
         window.expand('>');
      }

      return distanceTraveled;
   }

   protected final int advanceToTag(DataAccessPointer p) 
                                               throws AsyncEventException {
      return advanceToTag(p, Integer.MAX_VALUE);
   }

}
