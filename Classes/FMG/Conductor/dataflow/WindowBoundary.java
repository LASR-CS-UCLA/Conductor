package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataSegment;
import FMG.Conductor.util.Direction;

class WindowBoundary extends StreamElem {

   public int moveToNextEvent() {
      int distance = 0;

      while (true) {
         StreamElem target = next(Direction.up);
         if (!(target instanceof DataSegment)) {
            return distance;
         }
         swap(Direction.up);
         distance += ((DataSegment) target).length();
      }
   }

   public void moveByBytes(int distance) {

      while (distance > 0) {
         StreamElem se = next(Direction.up);

         if (se instanceof DataSegment) {
            DataSegment ds = (DataSegment) se;
            if (distance >= ds.length()) {
               distance -= ds.length();
               swap(Direction.up);
            } else {
               DataSegment tail = ds.getTail(ds.length() - distance);
               swap(Direction.up);
               ds.truncateBy(distance);
               insert(tail, Direction.up);
               distance = 0;
            }
         } else {
// TODO: be careful that user defined pointers, and opposite flowing segments
//       don't leave the window
System.err.println("**** Warning: swapping non-DataSegment (" + se +
                         ") out of window");
            swap(Direction.up);
         }
      }
   }

   public boolean isBoundary() {
      return true;
   }

   public Direction flowDir() {
      return Direction.up;
   }
}
