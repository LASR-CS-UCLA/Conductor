package FMG.Conductor.dataflow;

/**
 * The OutputClosedException is thrown by the AdaptorWindow whenever a window
 * operation could not complete because an EOF event was reached at the
 * output end of the window.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 *
 * @see FMG.Conductor.dataflow.AdaptorWindow
 */

public class OutputClosedException extends ClosureException {

   /**
    * Create a new OutputClosedException with no label.
    */
   public OutputClosedException() {
      super();
   }

   /**
    * Create a new OutputClosedException with a given textual label.  Note
    * the label is for debugging only.  It should not be tested in code
    * as it is subject ot change without notice.
    */
   public OutputClosedException(String s) {
      super(s);
   }
}
