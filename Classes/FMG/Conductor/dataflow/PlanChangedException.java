package FMG.Conductor.dataflow;

/**
 * The PlanChangedException is thrown by the AdaptorWindow whenever a window
 * operation could not complete because new plan reached the window.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 *
 * @see FMG.Conductor.dataflow.AdaptorWindow
 */

public class PlanChangedException extends AsyncEventException {

   /**
    * Create a new PlanChangedException with no label.
    */
   public PlanChangedException() {
      super();
   }

   /**
    * Create a new PlanChangedException with a given textual label.  Note
    * the label is for debugging only.  It should not be tested in code
    * as it is subject ot change without notice.
    */
   public PlanChangedException(String s) {
      super(s);
   }
}
