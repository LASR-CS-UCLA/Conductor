package FMG.Conductor.dataflow;

import FMG.Conductor.util.Direction;
import FMG.Conductor.util.IntP;
import FMG.Conductor.dataflow.messages.DataFragment;

public class UpstreamBoundary extends Boundary {

   public UpstreamBoundary() {
      super();
      lockDir = Direction.up;
      pair = new DownstreamBoundary(this);
      safeInsert(pair, Direction.up);
   }

   public UpstreamBoundary(DownstreamBoundary other) {
      super(other);
   }

   public DownstreamBoundary pair() {
      return (DownstreamBoundary) pair;
   }

   /* don't use this without making it safe */
//   public void advance(int distance) {
//      throw new RuntimeException("Operation not permitted");
//   }

   /* used by expand */
   public int movePastBytes() {
      Object origLock = lock;
      synchronized (lock) {
         int distance = 0;

         if (origLock != lock) {
            return movePastBytes();
         }
   
         while (true) {
            StreamElem target = safeNext(Direction.up);
            if ((target == null) || target.isEvent() || target.isBoundary()) {
               if (target.flowDir().isUp()) {
                  accessor.serviceComplete(this);
               }
               return distance;
            }
            safeSwap(Direction.up);
            distance += target.length();
         }
   
      }
   }
   
   /* used by expand (for forward events) */
   public StreamElem getAnEvent() {
      Object origLock = lock;
      synchronized (lock) {
         if (origLock != lock) {
            return getAnEvent();
         }

         StreamElem target = safeNext(Direction.up);
         if ((target == null) || (target.flowDir().isUp())) {
            accessor.serviceComplete(this);
            return null;
         } else if (target.isEvent()) {
            safeSwap(Direction.up);

            // is there more work to do in the future?
            StreamElem nextTarget = safeNext(Direction.up);
            if ((nextTarget == null) || (nextTarget.flowDir().isUp())) {
               accessor.serviceComplete(this);
            }

            return target;
         } else {
            return null;  /* this won't normally happen */
         }
         
      }
   }

   public StreamElem getOne() {
      Object origLock = lock;
      synchronized (lock) {
         if (origLock != lock) {
            return getOne();
         }

         StreamElem target = safeNext(Direction.up);
         if ((target != null) && (! target.flowDir().isUp())) {
            safeSwap(Direction.up);

            // is there more work to do in the future?
            StreamElem nextTarget = safeNext(Direction.up);
            if ((nextTarget == null) || (nextTarget.flowDir().isUp())) {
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
