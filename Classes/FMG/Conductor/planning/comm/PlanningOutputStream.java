package FMG.Conductor.planning.comm;

/**
 * The PlanningOutputStream is an implementation of the abstract class
 * BasicMessageOutputStream.  However, since BasicMessageOutputStream now
 * handles all message types in the system, no functionality is actually
 * added in this subclass.
 * <p>
 * This class should be used in conjunction with PlanningInputStream.
 * <p>
 * TODO: either shift planning-specific message handling to this class
 * or make BasicMessageOutputStream not abstract and get rid of this class.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.11 $
 *
 * @see FMG.Conductor.comm.BasicMessageOutputStream
 * @see FMG.Conductor.planning.comm.PlanningInputStream
 */

import java.io.*;

import FMG.Conductor.comm.*;

public class PlanningOutputStream extends BasicMessageOutputStream {

   /**
    * Creates a new PlanningOutputStream to write planning messages to
    * an existing output stream.
    * @param os The output stream to write messages to.
    */
   public PlanningOutputStream(OutputStream os) {
      super(os);
   }

}
