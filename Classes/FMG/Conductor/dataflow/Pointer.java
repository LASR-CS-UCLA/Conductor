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
      advancePointer(distance);
   }

   /* returns the number of StreamElem objects put (either created or moved) 
      downstream */
   protected int advancePointer(int distance) {

      int downCount = 0;

      while (distance > 0) {
         StreamElem se = next(Direction.up);

         if (distance >= se.length()) {

            distance -= se.length();
            super.swap(Direction.up);
            downCount += se.next(Direction.down).
                            handleNewAdjacent(Direction.up, se) + 1;
         } else {
            // This must be a data fragment!!!
            DataFragment df = (DataFragment) se;
            if (! df.migrateBytesTo(next(Direction.down), distance)) {
               df.split(distance);
               super.swap(Direction.up);
               downCount += df.next(Direction.down).
                               handleNewAdjacent(Direction.up, df) + 1;
               distance = 0;
            }
         }
      }
      return downCount;
   }
}
