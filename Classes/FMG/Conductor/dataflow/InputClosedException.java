package FMG.Conductor.dataflow;

/**
 * The InputClosedException is thrown by the AdaptorWindow whenever a window
 * operation could not complete because an EOF event was reached at the
 * input end of the window.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 *
 * @see FMG.Conductor.dataflow.AdaptorWindow
 */

public class InputClosedException extends ClosureException {

   /**
    * Create a new InputClosedException with no label.
    */
   public InputClosedException() {
      super();
   }

   /**
    * Create a new InputClosedException with a given textual label.  Note
    * the label is for debugging only.  It should not be tested in code
    * as it is subject ot change without notice.
    */
   public InputClosedException(String s) {
      super(s);
   }
}
