package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

class WindowBoundary extends Pointer {

   public int moveToNextEvent() {
      int distance = 0;

      while (true) {
         StreamElem target = next(Direction.up);
         if (!(target instanceof DataFragment)) {
            return distance;
         }
         swap(Direction.up);
         distance += target.length();
      }
   }

   public int distanceTo(byte targetByte) {
      return -1;
   }

   public boolean isBoundary() {
      return true;
   }

   public Direction flowDir() {
      return Direction.neutral;
   }
}
