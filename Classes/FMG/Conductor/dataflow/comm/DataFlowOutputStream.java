package FMG.Conductor.dataflow.comm;

import FMG.Conductor.comm.*;
import java.io.*;

/**
 * The DataFlowOutputStream is an implementation of the abstract class
 * BasicMessageOutputStream.  However, since BasicMessageOutputStream now
 * handles all message types in the system, no functionality is actually
 * added in this subclass.
 * <p>
 * This class should be used in conjunction with DataFlowInputStream.
 * <p>
 * TODO: either shift data-flow-specific message handling to this class
 * or make BasicMessageOutputStream not abstract and get rid of this class.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.9 $
 *
 * @see FMG.Conductor.comm.BasicMessageOutputStream
 * @see FMG.Conductor.dataflow.comm.DataFlowInputStream
 */
public class DataFlowOutputStream extends BasicMessageOutputStream {

   /**
    * Creates a new DataFlowOutputStream to write data flow messages to
    * an existing output stream.
    * @param os The output stream to write messages to.
    */
   public DataFlowOutputStream(OutputStream os) {
      super(os);
   }

}
