package FMG.Conductor.dataflow;

/**
 * The ClosureException is thrown by the AdaptorWindow whenever a window
 * operation could not complete because an EOF event was reached.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 *
 * @see FMG.Conductor.dataflow.AdaptorWindow
 */

public class ClosureException extends AsyncEventException {

   /**
    * Create a new ClosureException with no label.
    */
   public ClosureException() {
      super();
   }

   /**
    * Create a new ClosureException with a given textual label.  Note
    * the label is for debugging only.  It should not be tested in code
    * as it is subject ot change without notice.
    */
   public ClosureException(String s) {
      super(s);
   }
}
