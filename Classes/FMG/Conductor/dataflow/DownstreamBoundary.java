package FMG.Conductor.dataflow;

import FMG.Conductor.util.Direction;
import FMG.Conductor.util.IntP;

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
   public void advance(int distance) {
      Object origLock = lock;
      synchronized(lock) {
         waitForQueueSpace();

         if (origLock != lock) {
            advance(distance);
            return;
         }

         adjustQueueSize(advancePointer(distance));
      }
   } 

   /* used by contract(p) */
   public void moveToPointer(Pointer p) {
      Object origLock = lock;
      synchronized (lock) {
         int downCount = 0;

         waitForQueueSpace();

         if (origLock != lock) {
            moveToPointer(p);
            return;
         }

         for (StreamElem target=next(Direction.up); target != p;
              target=next(Direction.up)) {
            safeSwap(Direction.up);
            adjustQueueSize(target.proceed());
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
