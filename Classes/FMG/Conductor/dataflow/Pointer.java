package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

abstract class Pointer extends StreamElem {

   public boolean isEvent() {
      return false;
   }

   public void insertPointer(Pointer p) {
      insert(p, Direction.up);
   }

   public void advance(int distance) {
      while (distance > 0) {
         StreamElem se = next(Direction.up);

         if (distance >= se.length()) {

            distance -= se.length();
            super.swap(Direction.up);
         } else {
            // This must be a data fragment!!!
            DataFragment df = (DataFragment) se;
            if (! df.migrateBytesTo(next(Direction.down), distance)) {
               df.split(distance);
               super.swap(Direction.up);
               distance = 0;
            }
         }
      }
   }
}
