package FMG.Conductor.dataflow;

import FMG.Conductor.Conductor;
import FMG.Conductor.util.Direction;
import FMG.Conductor.util.IntP;

/*
 * TODO:
 *   - ass ReplaceBoundary functionality for adaptor removal
 */

public class Boundary extends Pointer {

   private static int queuingLimit = 
                Conductor.getIntProperty("QueuingLimit", Integer.MAX_VALUE);

   protected Boundary pair;
   protected StreamAccessor accessor;
   protected Object lock;
   protected Direction lockDir; /* direction of actions that require locking */

   protected IntP spaceRemaining;

   protected Boundary() {
      lock = new Object();
      spaceRemaining = new IntP(queuingLimit);
   }

   protected Boundary(Boundary pair) {
      this.pair = pair;
      lock = pair.lock;
      lockDir = pair.lockDir.opposite();
      spaceRemaining = pair.spaceRemaining;
   }

   void setAccessor(StreamAccessor sa) {
      accessor = sa;
   }

   /* the lock must already be held when this is called !!! */
   protected final void waitForQueueSpace() {
      while (spaceRemaining.val <= 0) {
//System.out.println("Waiting for queue space");
         try {
            lock.wait();
         } catch (InterruptedException e) {}
       }
//System.out.println("Got some");
   }

   /* the lock must already be held when this is called !!! */
   protected final void adjustQueueSize(int adjustment) {
      if (adjustment == 0) {
         return;
      }

      int prevSpaceRemaining = spaceRemaining.val;
      spaceRemaining.val -= adjustment;

      if ((prevSpaceRemaining <= 0) && (spaceRemaining.val > 0)) {
         lock.notifyAll();
      }
   }

   /* only to be used for insertion in unlocked portion of the stream */
   public void insert(StreamElem p, Direction dir) {
      if (dir.equals(lockDir)) {
         /* Nobody should be doing this.  Danger of violating locking. */
         throw new RuntimeException("Operation not permitted");
      } else {
         super.insert(p, dir);
      }
   }

   /* Nobody should be doing this.  Danger of violating locking. */
   public void swap(Direction dir) {
      throw new RuntimeException("Operation not permitted");
   }

   /* only to be used to access the unlocked portion of the stream */
   public StreamElem next(Direction dir) {
      if (dir.equals(lockDir)) {
         /* Nobody should be doing this.  Danger of violating locking. */
         throw new RuntimeException("Operation not permitted");
      } else {
         return super.next(dir);
      }
   }

   /* to be used only when it's already safe (we already have the lock) */
   protected StreamElem safeNext(Direction dir) {
      return super.next(dir);
   }

   /* to be used only when it's already safe (we already have the lock) */
   protected void safeSwap(Direction dir) {
      StreamElem target = safeNext(dir);

      if (! target.isEvent()) {
         /* adjust space remaining here for common case efficiency */
         if (dir.equals(lockDir)) {
            if (spaceRemaining.val == 0) {
               lock.notifyAll();
            }
            spaceRemaining.val++;
         } else {
            spaceRemaining.val--;
         }
      }

      target.removeSelf();
      safeInsert(target,dir.opposite());
   }

   /* to be used only when it's already safe (we already have the lock) */
   protected void safeInsert(StreamElem se, Direction dir) {
      super.insert(se, dir);
   }

   /* used to push events out of a window */
   public void swapEventOut() {
      synchronized (lock) {
         super.swap(lockDir.opposite());
         adjustQueueSize(super.next(lockDir).proceed());
      }
   }

   /* used by the input handler */
   public void putOneOut(StreamElem se) {
      synchronized (lock) {
         if (! se.isEvent()) {
            waitForQueueSpace();
         }
         super.insert(se, lockDir);
         adjustQueueSize(se.proceed() + (se.isEvent()? 0 : 1));
      }
   }

   public int distanceTo(byte targetByte) {
      return -1;
   }

   public boolean isBoundary() {
      return true;
   }

   public Direction flowDir() {
      return Direction.up;
   }

   /* if something new bumps into us from outside, signal the accessor */
   public int handleNewAdjacent(Direction dir, StreamElem se) {
      if (dir.equals(lockDir)) {
         accessor.needsService(this);
      }
      return 0;
   }

   public void replaceBoundary(Boundary replacement) {
      accessor.needsService(this);
      /* TODO: finish */
   }

}
