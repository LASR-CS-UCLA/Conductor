package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

/**
 * A Pointer is a StreamElement that can be advanced efficiently along
 * that data flow in an upstream manner.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $
 */

abstract class Pointer extends StreamElem {

   /**
    * Determine if this object is an event.  Pointers never are.
    * @return Always returns false.
    */
   public boolean isEvent() {
      return false;
   }

   /**
    * Insert a pointer immediately upstream of this one.
    * @param p The pointer to insert.
    * @return No return value.
    */
   public void insertPointer(Pointer p) {
      insert(p, Direction.up);
   }

   /**
    * Advance the pointer upstream by a certain number of bytes.  It is
    * assumed that the given number of bytes are present before the
    * next boundary.
    * @param distance The number of bytes to move past.
    * @return No return value.
    */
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
