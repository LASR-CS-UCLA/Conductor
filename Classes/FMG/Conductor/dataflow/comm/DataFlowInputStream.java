package FMG.Conductor.dataflow.comm;

import FMG.Conductor.comm.*;
import java.io.*;

/**
 * The DataFlowInputStream is an implementation of the abstract class
 * BasicMessageInputStream.  However, since BasicMessageInputStream now
 * handles all message types in the system, no functionality is actually
 * added in this subclass.
 * <p>
 * This class should be used in conjunction with DataFlowOutputStream.
 * <p>
 * TODO: either shift data-flow-specific message handling to this class
 * or make BasicMessageInputStream not abstract and get rid of this class.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 *
 * @see FMG.Conductor.comm.BasicMessageInputStream
 * @see FMG.Conductor.dataflow.comm.DataFlowOutputStream
 */

public class DataFlowInputStream extends BasicMessageInputStream {

   /**
    * Create a new DataFlowInputStream to read data flow messages from an
    * existing input stream.
    * @param is The input stream to read messages from.
    */
   public DataFlowInputStream(InputStream is) {
      super(is);
   }

}
