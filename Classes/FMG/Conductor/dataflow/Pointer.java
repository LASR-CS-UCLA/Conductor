package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

/**
 * A Pointer is a StreamElement that can be advanced efficiently along
 * that data flow in an upstream manner.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.12 $
 */

abstract class Pointer extends StreamElem {

   /**
    * Insert a pointer immediately upstream of this one.
    * @param p The pointer to insert.
    * @return No return value.
    */
   public void insertPointer(Pointer p) {
      insert(p, Direction.up);
   }

   /**
    * Advance the pointer upstream by a certain number of bytes.  If the
    * given number of bytes are not present, this call with advance the
    * pointer to the edge of the window.
    * @param distance The number of bytes to move past.
    * @return The distance actually traveled, which may be less than 
    *         <code>distance</code>.
    */
   public int advance(int distance) {
      int distToGo = distance;

      while (distToGo > 0) {
         StreamElem se = next(Direction.up);
         int seLen = se.length();

         if (se.isBoundary()) {
            return (distance - distToGo);
         }

         if (distToGo > seLen) {

            distToGo -= seLen;
// TODO: when this pointer moves from where it was, we may leave
//       two DataFragments separated that could be joined
            super.swap(Direction.up);
         } else {
            // This must be a data fragment!!!
            DataFragment df = (DataFragment) se;
            if (! df.migrateBytesTo(next(Direction.down), distToGo)) {
               if (distToGo < seLen) {
                  df.split(distToGo);
               }
               super.swap(Direction.up);
            }
            distToGo = 0;
         }
      }

      return distance;
   }

   /**
    * Advance the pointer upstream to the edge of the window.
    * @return The number of bytes passed.
    */
   public int advance() {
      int dist = 0;

// TODO: when this pointer moves from where it was, we may leave
//       two DataFragments separated that could be joined
      StreamElem se = next(Direction.up);
      while (!se.isBoundary()) {
         dist += se.length();
         super.swap(Direction.up);
         se = next(Direction.up);
      }

      return dist;
   }
}
