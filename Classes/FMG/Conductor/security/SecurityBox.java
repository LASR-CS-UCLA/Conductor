package FMG.Conductor.security;

import FMG.Conductor.planning.messages.PlanningMessage;
import FMG.Conductor.util.Debug;

/**
 * This abstract class is the superclass for all security box.  Each
 * security box filters all incoming and outgoing messages, allowing
 * each message to be authenticated and/or encrypted by replacing and/or
 * adding messages to be sent.
 * <p>
 * Each SecurityBox is associated with a SecurityCoordinator.  The 
 * SecurityCoordinator acts as implementation-independent glue between 
 * each SecurityBox and the Path object.  The particular subclass of 
 * SecurityBox that is desired is loaded by the SecurityCoordinator.
 * Messages as subsequently received from and delivered back to the 
 * SecurityCoordinator.
 * <p>
 * Each SecurityBox can be customized by providing a string parameter in
 * the security configuration file.  This string is passed to the
 * constructor and can be used to customize the instance of the class.
 * For instance, the string might specify the signature algorithm to use.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 *
 * @see FMG.Conductor.security.SecurityCoordinator
 */

public abstract class SecurityBox {

   /** Our security coordinator. */
   SecurityCoordinator coordinator;

   /**
    * Create a new security box.
    * @param coordinator Our security coordinator.
    * @param param A customization paramater taken from the security 
    *              configuration file.
    */
   public SecurityBox(SecurityCoordinator coordinator, String param) {
      this.coordinator = coordinator;
      if (Debug.level > Debug.SECURITY) {
         Debug.println("Security box " + this.getClass().getName() + 
                       " instantiated with parameter " + param);
      }
   }

   /**
    * Handle messages that have entered the node from the net.  Presumably,
    * some security-related messages will be received in addition to or
    * instead of the normal planning messages.  The security box should
    * turn these messages into normal planning messages and deliver them
    * to the path object by calling 
    * <code>SecurityCoordinator.deliverToPath()</code>.
    * Note that zero, one, or several messages can be delvered to the path
    * object for each call to this method.
    * @param m The message that has been received from the network.
    * @return No return value.
    */
   public abstract void handleIncoming(PlanningMessage m);

   /**
    * Handle messages that a Path object wants to send over the network
    * toward the server.  The message passed in the argument will be a
    * standard plannign message.  The security box will typically supplement
    * or replace this message with security messages containing authentication
    * information or encyrypted versions of data.  The security box can make
    * zero, one or several calls to 
    * <code>SecurityCoordinator.sendSToNet()</code> to deliver messages
    * to the network for each call to this method.
    * @param m The message to send over the network.
    * @return Returns false if message delivery failed, true if message
    *         delivery seemed to work (no guarantee).
    */
   public abstract boolean handleOutgoingToServer(PlanningMessage m);

   /**
    * Handle messages that a Path object wants to send over the network
    * toward the client.  The message passed in the argument will be a
    * standard plannign message.  The security box will typically supplement
    * or replace this message with security messages containing authentication
    * information or encyrypted versions of data.  The security box can make
    * zero, one or several calls to 
    * <code>SecurityCoordinator.sendCToNet()</code> to deliver messages
    * to the network for each call to this method.
    * @param m The message to send over the network.
    * @return Returns false if message delivery failed, true if message
    *         delivery seemed to work (no guarantee).
    */
   public abstract boolean handleOutgoingToClient(PlanningMessage m);

}
