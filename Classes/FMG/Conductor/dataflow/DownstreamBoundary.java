package FMG.Conductor.dataflow;

import FMG.Conductor.util.Direction;
import FMG.Conductor.util.IntP;
import FMG.Conductor.dataflow.messages.DataFragment;

public class DownstreamBoundary extends Boundary {

   public DownstreamBoundary() {
      super();
      lockDir = Direction.down;
      pair = new UpstreamBoundary(this);
      safeInsert(pair, Direction.down);
   }

   public DownstreamBoundary(UpstreamBoundary other) {
      super(other);
   }

   UpstreamBoundary pair() {
      return (UpstreamBoundary) pair;
   }

   /* used by contract(n) */
   /* NOTE: assumes we can move this distance! */
   /* prevents movement of user-level objects out of the window */
   public void advance(int distance) {
      Object origLock = lock;
      synchronized(lock) {
         waitForQueueSpace();

         /* make sure the lock wasn't swapped on us while we waited */
         if (origLock != lock) {
            advance(distance);
            return;
         }

         int downCount = 0;
         StreamElem prevPos = this;

         while (distance > 0) {
            StreamElem se = prevPos.next(Direction.up);

            if (se.isUserLevel()) {
               prevPos = se;     // skip this one to keep it in the window
            } else if (distance >= se.length()) {

               distance -= se.length();
               se.removeSelf();
               safeInsert(se, Direction.down);
               downCount += se.proceed() + (se.isEvent() ? 0 : 1);
            } else {
               // This must be a data fragment!!!
               DataFragment df = (DataFragment) se;
               if (! df.migrateBytesTo(next(Direction.down), distance)) {
                  df.split(distance);
                  df.removeSelf();
                  safeInsert(df, Direction.down);
                  downCount += df.proceed() + 1;
                  distance = 0;
               }
            }
         }


         adjustQueueSize(downCount);
      }
   } 

   /* used by contract(p) */
   // prevents user-level objects from leaving window
   public void moveToPointer(Pointer p) {
      Object origLock = lock;
      synchronized (lock) {
         int downCount = 0;

         waitForQueueSpace();

         if (origLock != lock) {
            moveToPointer(p);
            return;
         }

         StreamElem prevPos = this;
         for (StreamElem target=prevPos.next(Direction.up); target != p;
              target=prevPos.next(Direction.up)) {
            if (target.isUserLevel()) {
               prevPos = target;
            } else {
               target.removeSelf();
               safeInsert(target, Direction.down);
               adjustQueueSize(target.proceed());
            }
         }
      }
   }  

   /* used by expand (for reverse events) */
   public StreamElem getAnEvent() {
      Object origLock = lock;
      synchronized (lock) {
         if (origLock != lock) {
            return getAnEvent();
         }

         StreamElem target = safeNext(Direction.down);
         if ((! target.isBoundary()) && (target.flowDir().isUp())) {
            safeSwap(Direction.down);

            // See if there will be more work to do in the future
            StreamElem nextTarget = safeNext(Direction.down);
            if ((nextTarget.isBoundary()) || (! nextTarget.flowDir().isUp())) {
               accessor.serviceComplete(this);
            }

            return target;
         } else {
            accessor.serviceComplete(this);
            return null;
         }
      }
   }

}
