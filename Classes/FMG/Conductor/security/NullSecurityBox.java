package FMG.Conductor.security;

import FMG.Conductor.planning.messages.PlanningMessage;
import FMG.Conductor.util.Debug;

/**
 * The NullSecurityBox is an security box implementation that provides
 * no actual security.  All incoming and outoing messages are passed
 * along unmodified.
 * <p>
 * The parameter that can be used to customize some security boxes has no
 * affect on teh NullSecurityBox.
 * 
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 */

public class NullSecurityBox extends SecurityBox {

   /**
    * Create a new null security box object.
    * @param coordinator The coordinator for this object.
    * @param param The parameter specified by the user in the config file
    *              used to customize this instance of the class.
    */
   public NullSecurityBox(SecurityCoordinator coordinator, String param) {
      super(coordinator, param);
   }

   /**
    * Handle messages that come in from the network.  In particular, all
    * messages are forwarded as-is to the path object.
    * @param m The message that has been received from the network.
    * @return No return value.
    */
   public void handleIncoming(PlanningMessage m) {
      if (Debug.on) {
         Debug.println(Debug.SECURITY, Debug.MOREINFO, 
                       "NullSecurityBox.handleIncoming(" + m + ")");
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
      if (Debug.on) {
         Debug.println(Debug.SECURITY, Debug.MOREINFO, 
                       "NullSecurityBox.handleOutgoingToServer(" + m + ")");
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
      if (Debug.on) {
         Debug.println(Debug.SECURITY, Debug.MOREINFO, 
                       "NullSecurityBox.handleOutgoingToClient(" + m + ")");
      }
      return coordinator.sendCToNet(m);
   }

}
