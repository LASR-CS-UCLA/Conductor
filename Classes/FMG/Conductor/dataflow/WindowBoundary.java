package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

class WindowBoundary extends StreamElem {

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

   public void moveByBytes(int distance) {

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

   public boolean isBoundary() {
      return true;
   }

   public Direction flowDir() {
      return Direction.up;
   }
}
