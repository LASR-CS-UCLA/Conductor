package FMG.Conductor.dataflow;

import FMG.Conductor.util.*;

public abstract class StreamElem extends LLElem {

   public abstract boolean isBoundary();

   public abstract Direction flowDir();

   public final StreamElem next(Direction dir) {
      return (StreamElem) (dir.isUp() ? next : prev);
   }

   public void insert(StreamElem p, Direction dir) {
      if (dir.isUp()) {
         insertAfter(p);
      } else { 
         insertBefore(p);
      }
   }

   public int distanceTo(StreamElem other, Direction dir) {

      if (other == this) {
         return 0;
      }

      return length() + next(dir).distanceTo(other, dir);
   }

   public int length() {
      return 0;
   }

   public boolean containsByte(byte targetByte) {
      return false;
   }

   /* alwasy looking in the up direction */
   public int distanceTo(byte targetByte) {
      return next(Direction.up).distanceTo(targetByte);
   }

   public int distanceTo(StreamElem other) {
      if (other == this) {
         return 0;
      }

      /* assume up */
      for (StreamElem se = next(Direction.up); 
           se != null; se = next(Direction.up)) {
         if (se == other) {
            return distanceTo(other, Direction.up);
         }
      }

      /* nope, it must be down */
      return distanceTo(other, Direction.down);
   }

   public void swap(Direction dir) {
      if (dir.isUp()) {
         swapWithNext();
      } else {
         swapWithPrev();
      }
   }

   public void proceed() {
   }

}
