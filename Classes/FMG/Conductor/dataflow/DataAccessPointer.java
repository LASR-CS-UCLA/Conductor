package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.dataflow.messages.InterfaceControl;
import FMG.Conductor.util.Direction;

public class DataAccessPointer extends Pointer {

   public byte getByte(int targetPos) {
      StreamElem se = next(Direction.up);
      int pos = 0;

      while (!se.isBoundary()) {
         if (se instanceof DataFragment) {
            int len = se.length();
            if (pos + len > targetPos) {
               return ((DataFragment) se).getByte(targetPos - pos);
            }
            pos += len;
         }
         se = se.next(Direction.up);
      }
      throw new RuntimeException("getByte(): accessed data outside of window");
   }

   public void moveToByte(byte b) {
      int dist = distanceTo(b);
      if (dist == -1) {
         throw new RuntimeException("Attempt to move to non-existent byte");
      } else {
         advance(dist);
      }
   }

   public void movePastByte(byte b) {
      int dist = distanceTo(b);
      if (dist == -1) {
         throw new RuntimeException("Attempt to move to non-existent byte");
      } else {
         advance(dist+1);
      }
   }

   public void replaceByte(int targetPos, byte b) {
      StreamElem se = next(Direction.up);
      int pos = 0;

      while (!se.isBoundary()) {
         int len = se.length();
         if (pos + len > targetPos) {
            ((DataFragment) se).setByte(targetPos - pos, b);
            return;
         }
         pos += len;
         se = se.next(Direction.up);
      }
      throw new RuntimeException("getByte(): accessed data outside of window");
   }

   private int min(int i, int j) {
      return (i<j ? i : j);
   }

   public void getBytes(byte[] bytes, int targetPos, int start, int len) {
      StreamElem se = next(Direction.up);
      int bytesCopied = 0;

      if (len <= 0) {
         if (len == 0) {
            return;
         }
         throw new RuntimeException("Bad argumenet.");
      }

      while (!se.isBoundary()) {
         if (se instanceof DataFragment) {
            DataFragment df = (DataFragment) se;
            int segLen = df.length();

            if (segLen > start) {  /* found start? */
               /* get available bytes */
               int count = min(len - bytesCopied, segLen);
               df.getBytes(bytes, targetPos, start, count);
               bytesCopied += count;
               targetPos += count;
               start = 0;   /* subsequent copies start from first byte */

               if (bytesCopied >= len) {
                  if (bytesCopied > len) {
                     throw new RuntimeException("this shouldn't happen");
                  }
                  return;
               }

            } else {   /* still looking for start */
               start -= segLen;
            }
         }
         se = se.next(Direction.up);
      }
      throw new RuntimeException("getByte(): accessed data outside of window");
   }

   /* targetStart is relative to my position */
   public void replaceBytes(byte[] bytes, int sourceStart, int sourceLen, 
                            int targetStart, int targetLen) {
      StreamElem se;
      DataFragment first = null;  /* segment starting with first byte of data 
                                    to replace */
      StreamElem last = null;   /* segment starting after last byte of data 
                                    to replace */

      if ((sourceLen == 0) && (targetLen == 0)) {
         return;
      }

      if ((sourceLen < 0) && (targetLen < 0)) {
         throw new RuntimeException("Bad argument");
      }

      /* find first segment */
      for (se = next(Direction.up); (!se.isBoundary()); 
                                              se = se.next(Direction.up)) {
         if (se instanceof DataFragment) {
            DataFragment df = (DataFragment) se;
            int segLen = df.length();

            if (segLen < targetStart) {
               /* not there yet */
               targetStart -= segLen;
            } else {
               if (targetStart != 0) {
                  /* split the segment if we didn't fall at the start of one */
                  first = df.split(targetStart + 1);
               } else {
                  first = df;
               }
               break;
            }
         }
      }

      if (first == null) {
         throw new RuntimeException("This shouldn't happen");
      }

      /* find last segment */
      for (se = first; !se.isBoundary(); se = se.next(Direction.up)) {
         if (se instanceof DataFragment) {
            DataFragment df = (DataFragment) se;
            int segLen = df.length();

            if (segLen <= targetLen) {
               /* not there yet */
               targetLen -= segLen;
            } else {
               if (targetLen != 0) {
                  /* split the segment if we didn't fall at the start of one */
                  last = df.split(targetLen);
               } else {
                  last = df;
               }
               break;
            }
         }
      }

      if (last == null) {
         last = se;
      }

      /* TODO: do segment combination here */
      /* TODO: deal with non-data segments */

      /* remove everything between first and last */
      se = first;
      while (se != last) {
         StreamElem nextElem = se.next(Direction.up);
         se.removeSelf();
         se.recycle();
         se = nextElem;
      }
      /* Note: variable first is no longer valid here */

      /* TODO: use appropriate segment id */

      /* insert the new data */
      while (sourceLen > 0) {
         DataFragment newFragment = DataFragment.getNewMessage(bytes, 
                                                       sourceStart, sourceLen);
         sourceLen -= newFragment.length();
         sourceStart += newFragment.length();
         last.insert(newFragment, Direction.down);
      }
   }

   public void interfaceOn() {
      insert(InterfaceControl.getNewMessage(true), Direction.down);
   }

   public void interfaceOff() {
      insert(InterfaceControl.getNewMessage(false), Direction.down);
   }

   public boolean isBoundary() {
// TODO: this should be false, test it later
      return true;
   }

   public Direction flowDir() {
      return Direction.up;
   }

}
