package FMG.Conductor.comm;

/**
 * This exception is used by the MessageSync class to indicate that
 * the message flow has been closed by a <code>close()</code> call.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.4 $
 *
 * @see FMG.Conductor.comm.MessageSync
 */

public class MessageFlowClosed extends Exception {

   /**
    * Create a new exception.
    */
   public MessageFlowClosed() {
      super();
   }

   /**
    * Create a new exception with the given message.
    * @param msg The message to put in the exception.
    */
   public MessageFlowClosed(String msg) {
      super(msg);
   }
}
