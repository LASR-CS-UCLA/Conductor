package FMG.Conductor.dataflow;

import FMG.Conductor.util.*;

public abstract class StreamElem extends LLElem {

   public abstract boolean isBoundary();

   public abstract boolean isEvent();

   public boolean isUserLevel() {
      return false;
   }

   public abstract Direction flowDir();

   public StreamElem next(Direction dir) {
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
      StreamElem target=next(dir);
      removeSelf();
      target.insert(this, dir);
   }

   /* common type of proceed for neutral messages */
   protected int neutralProceed() {
      StreamElem prevNeighbor = null; 
      int ret = 0;
   
      for (StreamElem neighbor = next(Direction.down);
           (neighbor!=null) && (neighbor != prevNeighbor);
           neighbor = next(Direction.down)) {
         ret += neighbor.handleNewAdjacent(Direction.up, this);
         prevNeighbor = neighbor;
      }
      return ret;
   }

   /* return value is the queue size adjustment */
   public int proceed() {
      return 0;
   }

   /* returns true if this even still needs to be dealt with */
   public boolean handleEntry(StreamAccessor sa) {
      return true;
   }

   public boolean handleExit(StreamAccessor sa) {
      return true;
   }

   /* return value is the queue size adjustment */
   public int handleNewAdjacent(Direction dir, StreamElem se) {
      return 0;
   }

}
