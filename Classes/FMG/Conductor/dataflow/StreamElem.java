package FMG.Conductor.dataflow;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.messages.DataSegment;

public abstract class StreamElem extends LLElem {

   public abstract boolean isBoundary();

   public abstract Direction flowDir();

   public StreamElem next(Direction dir) {
      return (StreamElem) (dir.isUp() ? next() : prev());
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

      int dist = 0;

      for (StreamElem se = next(dir); se != other; se = se.next(dir)) {
         if (se instanceof DataSegment) {
            dist += ((DataSegment) se).length();
         }
      }

      return dist;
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
