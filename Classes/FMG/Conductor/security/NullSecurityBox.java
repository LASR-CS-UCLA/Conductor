package FMG.Conductor.security;

import FMG.Conductor.planning.messages.PlanningMessage;
import FMG.Conductor.util.Debug;

/**
 * The NullSecurityBox is an security box implementation that provides
 * no actual security.  All incoming and outoing messages are passed
 * along unmodified.
 * 
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */

public class NullSecurityBox extends SecurityBox {

   /**
    * Create a new null security box object.
    * @param coordinator The coordinator for this object.
    */
   public NullSecurityBox(SecurityCoordinator coordinator) {
      super(coordinator);
   }

   /**
    * Handle messages that come in from the network.  In particular, all
    * messages are forwarded as-is to the path object.
    * @param m The message that has been received from the network.
    * @return No return value.
    */
   public void handleIncoming(PlanningMessage m) {
      if (Debug.level > Debug.SECURITY) {
         Debug.println("NullSecurityBox.handleIncoming(" + m + ")");
      }
      coordinator.deliverToPath(m);
   }

   /**
    * Handle messages that the path object is trying to send over the
    * network toward the server.  In particular, all messages will
    * be transmitted as-is.
    * @param m The message that is to be transmitted.
    * @return False if a failure occurs while sending.  True if it appears
    *         that transmission was successful (not guaranteed).
    */
   public boolean handleOutgoingToServer(PlanningMessage m) {
      if (Debug.level > Debug.SECURITY) {
         Debug.println("NullSecurityBox.handleOutgoingToServer(" + m + ")");
      }
      return coordinator.sendSToNet(m);
   }

   /**
    * Handle messages that the path object is trying to send over the
    * network toward the client.  In particular, all messages will
    * be transmitted as-is.
    * @param m The message that is to be transmitted.
    * @return False if a failure occurs while sending.  True if it appears
    *         that transmission was successful (not guaranteed).
    */
   public boolean handleOutgoingToClient(PlanningMessage m) {
      if (Debug.level > Debug.SECURITY) {
         Debug.println("NullSecurityBox.handleOutgoingToClient(" + m + ")");
      }
      return coordinator.sendCToNet(m);
   }

}
