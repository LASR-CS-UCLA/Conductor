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
System.out.println("### WindowBoundary: moving past " + target);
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
System.out.println("### WindowBoundary: moved past all of message " + ds);
            } else {
               DataSegment tail = ds.getTail(distance);
               ds.truncateBy(distance);
               insert(tail, Direction.down);
               distance = 0;
System.out.println("### WindowBoundary: moved past PART of message " + tail);
            }
         } else {
// TODO: be careful that user defined pointers, and opposite flowing segments
//       don't leave the window
System.out.println("**** Warning: swapping non-DataSegment (" + se +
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
