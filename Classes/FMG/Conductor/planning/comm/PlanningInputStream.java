package FMG.Conductor.planning.comm;

import FMG.Conductor.comm.*;
import java.io.*;

/**
 * The PlanningInputStream is an implementation of the abstract class 
 * BasicMessageInputStream.  However, since BasicMessageInputStream now
 * handles all message types in the system, no functionality is actually 
 * added in this subclass.
 * <p>
 * This class should be used in conjunction with PlanningOutputStream.
 * <p>
 * TODO: either shift planning-specific message handling to this class
 * or make BasicMessageInputStream not abstract and get rid of this class.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.9 $
 *
 * @see FMG.Conductor.comm.BasicMessageInputStream
 * @see FMG.Conductor.planning.comm.PlanningOutputStream
 */

public class PlanningInputStream extends BasicMessageInputStream {

   /**
    * Create a new PlanningInputStream to read planning messages from an
    * existing input stream.
    * @param is The input stream to read messages from.
    */
   public PlanningInputStream(InputStream is) {
      super(is);
   }

}
