package FMG.Conductor.util;

/**
 * This object provides a pointer to a mutable integer.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class IntP {
   /**
    * The integer value stored.
    */
   public int val;

   /**
    * This constructor creates a new integer pointer object.  The value
    * stored is initially zero.
    */
   public IntP() {
      val = 0;
   }

   /**
    * This constructor creates a new integer pointer object.
    * @param startVal The starting value for this integer.
    */
   public IntP(int startVal) {
      val = startVal;
   }
}
