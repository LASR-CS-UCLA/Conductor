package FMG.ConductorExt.adaptors.http;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Bytes;

public class HtmlAdaptor extends HttpResponseAdaptor {
   public HtmlAdaptor(AdaptorWindow window) {
      super(window);
   }

   // assumes we're adjacent to the tag
   // assumes we got here by calling advanceToTag
   protected final boolean testTagName(DataAccessPointer p, String name)
                                                throws AsyncEventException {
      // ensure we know the case of the name
      name = name.toLowerCase();

      // assume the tag is already there (as guauranteed by advanceToTag())
      int tagLen = p.distanceTo((byte) '>');
      tagLen--;       // don't include start bracket in lenth count

      // check the size
      if (name.length() > tagLen) {
         return false;
      }

      // convert the name to bytes
      byte[] nameBytes = name.getBytes();

      for (int i=0; i<nameBytes.length; i++) {
         if (nameBytes[i] != Bytes.toLowerCase(p.getByte(i+1))) {
            return false;
         }
      }

      return true;
   }

// TODO: it would be nice to constrain my movement to a given distance
// NOTE: can do this if we use expand() instead of expand(byte) and then
//       count bytes to make sure we don't go too far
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

   protected final void advanceToTag(DataAccessPointer p) 
                                               throws AsyncEventException {
      advanceToTag(p, Integer.MAX_VALUE);
   }

}
