package FMG.Conductor.security;

import java.io.*;
import java.net.*;
import java.lang.reflect.*;
import java.util.Hashtable;

import FMG.Conductor.planning.messages.PlanningMessage;
import FMG.Conductor.planning.Path;
import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.Debug;

/**
 * The SecurityCoordinator acts as glue between a Path object and a 
 * SecurityBox object.  In addition, the SecurityCoordinator selects
 * and instantiates an appropraite SecurityBox implementation based
 * on user preferences and the method selected by the client node.
 * <p>
 * The SecurityCoordinator accepts messages that have been received
 * from the network and forwards them to the SecurityBox and provides
 * the methods which allow the SecurityBox to deliver one or more
 * resulting messages to the Path object.
 * <p>
 * The SecurityCoordinator also accepts messages from the Path object that
 * are intended to be transmitted across the network, gives them to
 * the SecurityBox, and provides the SecurityBox with the methods required
 * to effect transmission of one or more resulting messages.
 * <p>
 * The name of the configuration file for this class is specified in the
 * property "SecurityConfig".  The value for this property can contain
 * the string "${HOSTNAME}" which will be replaced by the name of the actual
 * host.  The configuration file for this class lists the class names of 
 * subclasses of SecurityBox that implement security models acceptable to 
 * the user.  The first listed class name is the default SecurityBox type 
 * for connections initiated by the user.
 * <p>
 * TODO: The reliability level for the SecuritySelector is very low.  We
 *       simply expect that if SendSToNet returns true, then it was received.
 *       This should be fixed.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public final class SecurityCoordinator {

   /** Should a security module be used during planning? The default is no. */
   private static boolean securityEnabled = 
                     Conductor.getBooleanProperty("UseSecurePlanning", false);

   /** 
    * The name of the security configuration file.  The default name is 
    * "./security.cfg"
    */
   private static final String CONFIG_FILE = configFileName();

   /**
    * The class name of the default security box to use for new connections.
    */
   private static String defaultBoxName;

   /**
    * A hashed list of constructors for SecurityBox objects of all allowable 
    * types.
    */
   private static Hashtable boxConstructors = new Hashtable();

   /** The path object with which this SecurityCoordinator is assocaited.  */
   private Path path;

   /** The id of this connection */
   private ConnID connID;

   /** The security box for this connection, if one is instantiated. */
   private SecurityBox box;

   /** A selector that has yet to be successfully sent to our neighbor. */
   private SecuritySelector selector;

   /** Is this the root node? */
   private boolean isRoot;

   /** Is this the planner node? */
   private boolean isPlanner;

   /**
    * Read the configuration file and record the name of the default
    * SecurityBox class as well as constructors for all permissible
    * SecurityBox classes.
    */
   static {
      Class[] paramTypes = new Class[1];
      paramTypes[0]=SecurityCoordinator.class;

      if (securityEnabled) {
         try {
            BufferedReader config = new BufferedReader(
                                     new FileReader(CONFIG_FILE));
            for (String name = config.readLine(); name != null; 
                 name = config.readLine()) {
               try {
                  if (! name.startsWith("#")) {  // skip comments
                     /* Create the constructor and record it for future use */
                     Class boxClass = Class.forName(name);
                     boxConstructors.put(name, 
                                         boxClass.getConstructor(paramTypes));

                     /* Record the first one as the default */
                     if (defaultBoxName == null) {
                        defaultBoxName = name;
                     }
                  }
               } catch (Exception e) {
                  Debug.println("Warning: Error loading SecurityBox class (" + 
                          name + ")");

                  /* 
                   * If there's no default yet, warn the user.  He thinks
                   * the first one was going to be the default.
                   */
                  if (defaultBoxName ==  null) {
                     Debug.println("         " + name + 
                                   " can't be made default!!!");
                  }
               }
            }

         } catch (IOException e) {
            if (Debug.level > Debug.WARNING) {
               Debug.println("Warning: Error reading security config file (" + 
                             CONFIG_FILE + ")");
            }
            /* security will be disabled below */
         }

         /*
          * If there's no default, then no boxes were found, so disable 
          * security.
          */
         if (defaultBoxName == null) {
            if (Debug.level > Debug.WARNING) {
               Debug.println("Warning: No security boxes found.  " + 
                             "Security disabled!");
            }
            securityEnabled = false;
         }
      }
   }

   /**
    * Create a new SecurityCoordinator associated with a particular path.
    * @param path The path object with which we communicate.
    * @param connID The id of the connection with which we are associated.
    * @param isRoot Is this the root node?
    */
   public SecurityCoordinator(Path path, ConnID connID, 
                              NodeID sourceAddr, int sourcePort, 
                              NodeID targetAddr, int targetPort) {
      this.path = path;
      this.connID = connID.duplicate();

      isRoot = sourceAddr.isLocalNode();
      isPlanner = targetAddr.isLocalNode();

      if (isRoot && securityEnabled) {
         box = createSecurityBox(defaultBoxName);

         // Try to tell our neighbor what kind of security box to use
         selector = SecuritySelector.getNewMessage(connID, defaultBoxName);
         if (path.sendSToNet(selector)) {
            // Assume it was received sucessfully.
            selector = null;
         }
      }
   }

   /**
    * Initialize Conductor security.  In particular, register the message
    * types used by the SecurityCoordinator.
    * @return No return value.
    */
   public static void initialize() {
      SecuritySelector.registerSelf();
   }

   /**
    * Obtain the configuration file name.  The base name is obtained from
    * the SecurityConfig property in the properties file.  If the property is
    * not found, the default value of "./security.cfg" is used.  If the
    * base name contains "${HOSTNAME}", this string is replaced with the
    * hostname of the local host.
    * @return The name of the security configuration file as specified by
    *         the user or the default value.
    */
   private static String configFileName() {
      // Get the file name from the properties
      String basename = 
         Conductor.getProperty("SecurityConfig", "./security.cfg");

      int index = basename.indexOf("${HOSTNAME}");

      if (index == -1) {  // ${HOSTNAME} is not present in the file name
         return basename;

      } else {  // ${HOSTNAME} is present in the requested file name
         try {
            // Get the name of the local host
            String hostname = InetAddress.getLocalHost().getHostName();

            // replace ${HOSTNAME} with the host name and return
            return basename.substring(0, index) + hostname + 
                   basename.substring(index + 11, basename.length());

         } catch (UnknownHostException e) {
            throw new RuntimeException("Unexpected error: " + e);
         }
      }

   }

   /**
    * Create a new security box from the given specifier (a class name).
    * If this SecurityBox type is among those allowed by the config file,
    * one is created using the previously created constructor object.
    * If the specified type of SecurityBox is not allowed, null is returned.
    * @param boxName A specifier for the type of security box desired 
    *                (the class name).
    * @return A new Security box of the specified type if this type is allowed
    *         by the user, or null otherwise.
    */
   private SecurityBox createSecurityBox(String boxName) {
      try {
         Object[] args = new Object[1];
         args[0] = this;

         Constructor constructor = 
                    (Constructor) boxConstructors.get(boxName);
         if (constructor == null) {
            return null;
         } else {
            return (SecurityBox) constructor.newInstance(args);
         }

      } catch (Exception e) {
         // The constructor failed!
         if (Debug.level > Debug.WARNING) {
            Debug.println("Warning: could not instantiate security box: " + 
                          boxName + " (" + e + ")");
         }
         return null;
      }
   }

   /**
    * Is the specified security box type one of the ones allowed by the
    * user (ie, specified in the config file)?
    * @param boxName A specifier for the type of security box desired 
    *                (the class name).
    * @return True iff the specified security box type is acceptable to the 
    *         user.
    */
   private boolean allowedBox(String boxName) {
      return boxConstructors.containsKey(boxName);
   }

   /**
    * This method is called by the Path object for messages received from
    * the network.  If security is disabled these messages are delivered
    * back to the Path object for processing.  If security is enabled,
    * the messages are delivered to the security box.  This method also
    * handles the SecuritySelector object which causes an appropraite
    * security box to be instantiated if allowed by the config file.
    * @param m The mssage received from the network.
    * @return No return value.
    */
   public void handleIncoming(PlanningMessage m) {
      if (securityEnabled) {

         if (m instanceof SecuritySelector) {

            if (box == null) {
               // Try to instantiate a new box

               String requestedBoxName = ((SecuritySelector) m).boxName;

               // Is the requested box allowed?
               if (allowedBox(requestedBoxName)) {
                  if (Debug.level > Debug.SECURITY) {
                     Debug.println("Instantiating security box: " + 
                                   requestedBoxName);
                  }
                  // instantiate the new box
                  box = createSecurityBox(requestedBoxName);
               } else {
                  if (Debug.level > Debug.WARNING) {
                     Debug.println("Warning: The requested security box (" + 
                                   requestedBoxName + ") was denied");
                  }
               }

               if (! isPlanner) {
                  // Forward to the next node
                  if (! path.sendSToNet(m)) {
                     // If failure occurs, try again later
                     selector = (SecuritySelector) m;
                  }
              } else {
                 m.recycle();
              }
            } else {
               // we already got a selector previously, throw this one away
               m.recycle();
            }
         } else {
            if (box != null) {
               // normal case, security is in place, pass message to box
               box.handleIncoming(m);

            } else {
               /*
                * There is no security box.  This only happens if no box
                * has been requested (perhaps security is disabled on the 
                * client) or if the requested box has been rejected.
                */
               deliverOrForward(m);
            }
         }

      } else {     // Security is disabled!
         deliverOrForward(m);
      }
   }

   /**
    * Handle the case in which a message is received, but there is no
    * security in place.  Such a message should either be delivered to
    * the path object or, if the message is security-related, forwarded
    * to the next node.
    * <p>
    * TODO: When forwarding messages, there is no reliability mechanism!
    *       If sendSToNet() fails, we will never detect it!  But, this 
    *       should only happen when some nodes are using security and others 
    *       are not.
    * @param m The message that has been received.
    * @return No return value.
    */
   private void deliverOrForward(PlanningMessage m) {
      if (m.handledByPath()) {   // Can we deliver to the Path?
         path.handleMessage(m);
      } else {
         // Can't deliver to path, so forward to the next node
         if (m.flowDir().isUp()) {
            // use local function in case we haven't sent the selector
            sendSToNet(m);
         } else {
            path.sendCToNet(m);
         }
      }
   }

   /**
    * This method is used by implementations of SecurityBox to delver messages
    * to the Path object for processing.
    * @param m The message to deliver to the path object.
    * @return No return value.
    */
   public void deliverToPath(PlanningMessage m) {
      path.handleMessage(m);
   }

   /**
    * This method is called by the Path object to send a message over the
    * network in the direction of the server.  If security is disabled,
    * the message is delivered back to the Path object for transmission.
    * If security is enabled, the message is delivered to the security box.
    * @param m The message that the Path object wants to transmit.
    * @return False if an error occurs during tranmission.  True if no error
    *         occurs (but delivery is not guaranteed).
    */
   public boolean handleOutgoingToServer(PlanningMessage m) {
      if (securityEnabled && (box != null)) {
         return box.handleOutgoingToServer(m);
      } else {
         // use local function in case we haven't yet sent the selector
         return sendSToNet(m);
      }
   }

   /**
    * This method is used by the SecurityBox to cause actual transmission
    * of messages, across the net, toward the server.  Transmission is 
    * accomplished by passing the message to the Path object for transmission.
    * @param m The message to transmit.
    * @return False if an error occurs during tranmission.  True if no error
    *         occurs (but delivery is not guaranteed).
    */
   public boolean sendSToNet(PlanningMessage m) {
      // If the selector has not been successfully sent yet, send it first
      if (selector != null) {
         if (path.sendSToNet(selector)) {
            selector = null;
         } else {
            return false;
         }
      }

      // Ask the path object to send the message
      return path.sendSToNet(m);
   }

   /**
    * This method is called by the Path object to send a message over the
    * network in the direction of the client.  If security is disabled,
    * the message is delivered back to the Path object for transmission.
    * If security is enabled, the message is delivered to the security box.
    * @param m The message that the Path object wants to transmit.
    * @return False if an error occurs during tranmission.  True if no error
    *         occurs (but delivery is not guaranteed).
    */
   public boolean handleOutgoingToClient(PlanningMessage m) {
      if (securityEnabled && (box != null)) {
         return box.handleOutgoingToClient(m);
      } else {
         return path.sendCToNet(m);
      }
   }

   /**
    * This method is used by the SecurityBox to cause actual transmission
    * of messages, across the net, toward the client.  Transmission is 
    * accomplished by passing the message to the Path object for transmission.
    * @param m The message to transmit.
    * @return False if an error occurs during tranmission.  True if no error
    *         occurs (but delivery is not guaranteed).
    */
   public boolean sendCToNet(PlanningMessage m) {
      return path.sendCToNet(m);
   }

}
