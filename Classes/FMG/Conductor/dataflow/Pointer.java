package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

abstract class Pointer extends StreamElem {

   public void insertPointer(Pointer p) {
      insert(p, Direction.up);
   }

   public void advance(int distance) {

      while (distance > 0) {
         StreamElem se = next(Direction.up);

         if (distance >= se.length()) {
            if (!(se instanceof DataFragment)) {
               /*
                * TODO: be careful that user defined pointers, and opposite
                *       flowing segments don't leave the window
                */
               System.err.println("**** Warning: swapping non-DataFragment ("
                                  + se + ") out of window");
            }

            distance -= se.length();
            swap(Direction.up);
         } else {
/*
 * TODO: should have a special case for when we are straddled by two
 *       DataFragment objects and they point to the same data block
 */
            if (se instanceof DataFragment) {
               DataFragment df = (DataFragment) se;
               df.split(distance);
               swap(Direction.up);
               distance = 0;
            } else {
               throw new RuntimeException("This shouldn't happen.");
            }
         }
      }
   }
}
