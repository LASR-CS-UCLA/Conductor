package FMG.Conductor.dataflow;

/**
 * The RollbackOccurredException is thrown by the AdaptorWindow whenever 
 * a window operation resulted in the detection of a rollback.  Rollbacks
 * are triggered by failures elsewhere in the system.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 *
 * @see FMG.Conductor.dataflow.AdaptorWindow
 */

public class RollbackOccurredException extends AsyncEventException {

   /**
    * Create a new RollbackOccurredException with no label.
    */
   public RollbackOccurredException() {
      super();
   }

   /**
    * Create a new RollbackOccurredException with a given textual label.  Note
    * the label is for debugging only.  It should not be tested in code
    * as it is subject ot change without notice.
    */
   public RollbackOccurredException(String s) {
      super(s);
   }
}
