package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

// TODO: deal with segment numbering issues

public class BlockModPointer extends DataAccessPointer {

   boolean blockModMode = false;
   boolean atEOS = true;
   int segmentId;

   public void blockModStart() {
      if (blockModMode) {
         throw new RuntimeException("Operation not permitted in block mode");
      }
      blockModMode = true;
      atEOS = true;
   }

   public void blockModEnd() {
      if (!blockModMode) {
         throw new RuntimeException("Operation only permitted in block mode");
      }

      if (atEOS) {
         DataFragment newFragment = DataFragment.getNewMessage(null, 0, 0);
         newFragment.makeBlockEnd(segmentId);
         insert(newFragment, Direction.down);
// TODO: is this always OK?
         newFragment.proceed();
      }

      blockModMode = false;
   }

   public void insertBytes(byte[] bytes, int sourceStart, int sourceLen) {
      if (!blockModMode) {
         throw new RuntimeException("Operation only permitted in block mode");
      }

      while (sourceLen > 0) {
         DataFragment newFragment = DataFragment.getNewMessage(bytes,
                                                       sourceStart, sourceLen);
         newFragment.makeBlock();
         sourceLen -= newFragment.length();
         sourceStart += newFragment.length();
         insert(newFragment, Direction.down);
      }
   }

   public void deleteBytes(int len) {
      if (len == 0) {
         return;
      }

      // do the operation and find out what happened
      super.replaceBytes(null, 0, 0, 0, len);

      if (blockModMode) {
         DataFragment deleted = (DataFragment) next(Direction.up);

         // record where we ended up
         atEOS = deleted.isEndOfSegment();
         segmentId = deleted.segmentID();

         // no longer need this guy
         deleted.removeSelf();
         deleted.recycle();
      }
   }

   public void replaceBytes(byte[] bytes, int sourceStart, int sourceLen, 
                            int targetStart, int targetLen) {
      if ((sourceLen == 0) && blockModMode) {
         throw new RuntimeException("should call deleteBytes instead");
      } else {
         super.replaceBytes(bytes, sourceStart, sourceLen, 
                                   targetStart, targetLen);
      }
   }

   public void advance(int distance) {
      if (blockModMode) {
         // remember the boundary of what was already downstream
         StreamElem oldNext = next(Direction.down);

         // advance the requested distance
         super.advance(distance);

// TODO: what if segment combination occurs?  oldNext will still be there

         // get the last segment Id
         if (oldNext != next(Direction.down)) {
            DataFragment df = (DataFragment) next(Direction.down);
            atEOS = df.isEndOfSegment();
            segmentId = df.segmentID();
         }

         // mark the segments that passed by as a block
         for (StreamElem se = next(Direction.down); 
              se != oldNext; se = se.next(Direction.down)) {
            if (se instanceof DataFragment) {
               ((DataFragment) se).makeBlock();
            }
         }
      } else {
         super.advance(distance);
      }
   }

// TODO: really should protect users from doing this in block mode
//   public void removeSelf() {
//      if (blockModMode) {
//         throw new RuntimeException("Operation not permitted in block mode");
//      }
//
//      super.removeSelf();
//   }

}
