package FMG.Conductor.util;

/**
 * This interface is used by a Timer object to tell another object that a
 * previously specified timer has expired.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public interface Timeable {

   /**
    * This method will be called by the Timer object when a timer set for
    * this object expires.
    * @return No return value.
    */
   abstract void timeExpired();
}
