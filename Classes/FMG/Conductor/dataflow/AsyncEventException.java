package FMG.Conductor.dataflow;

/**
 * The AsyncEventException is thrown by the AdaptorWindow whenever a window
 * operation could not complete because of some event.  Typically this occurs
 * if the event either prevents the request operation or changes the 
 * environment in which that event would be applied.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 *
 * @see FMG.Conductor.dataflow.AdaptorWindow
 */

public class AsyncEventException extends Exception {

   /**
    * Create a new AsyncEventException with no label.
    */
   public AsyncEventException() {
      super();
   }

   /**
    * Create a new AsyncEventException with a given textual label.  Note
    * the label is for debugging only.  It should not be tested in code
    * as it is subject ot change without notice.
    */
   public AsyncEventException(String s) {
      super(s);
   }
}
