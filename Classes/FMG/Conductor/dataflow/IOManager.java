package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.planning.Path;
import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;

import java.util.*;
import java.net.*;
import java.io.*;

/**
 * The IOManager object acts as a single point of focus for communication
 * to the next node along a data path.  For each connection, there will
 * be communication torward the client and communication toward the server.
 * An IOManager manages IO objects communicating in one direction or the
 * other.  Typically, both directions of data flow to and from the 
 * adjacent node are handled.
 * <p>
 * The IOManager also includes routines allowing other objects like the
 * Interceptor, the ConductorServer, and the Path object to interact with 
 * IO objects and for IO objects to report events that occur.
 * <p>
 * IOManager objects are always created in pairs.
 * <p>
 * TODO: Perhaps a better way to handle IO objects is this:
 *       The IOManager creates two threads, one for input and one for output.
 *       When a connection is needed, an appropriate object is created and
 *       a call is made to the handler.
 *       When a failure occurs, or if a SwitchPlan is received, the IO object
 *       returns a message back to the IOManager, which can then create a new
 *       object.
 *                 THIS CAN'T WORK
 *                     even with one direction of flow, we need two threads
 *       Also, make them in pairs, but make them unspecialized.  Only 
 *       specialize once a call is made to establish function (ie, handle this
 *       raw socket, or handle this Conductor socket, or handle this 
 *       SwitchPlan message).
 * 
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.21 $
 *
 * @see FMG.Conductor.dataflow.comm.Interceptor
 * @see FMG.Conductor.dataflow.comm.ConductorServer
 * @see FMG.Conductor.planning.Path
 */

public class IOManager {

   /*
    * Static data
    */

   /** The list of active IOManagers for connectivity toward the server. */
   private static Hashtable upList = new Hashtable();

   /** The list of active IOManagers for connectivity toward the client. */
   private static Hashtable downList = new Hashtable();


   /*
    * Instance variables.
    */

   /** The boundary for outbound data flow */
   protected UpstreamBoundary upstreamBoundary;

   /** The boundary for outbound data flow */
   protected DownstreamBoundary downstreamBoundary;

   /** The current input object.  Might be the same as outputIO. */
   protected IO inputIO;

   /** The current output object.  Might be the same as inputIO. */
   protected IO outputIO;

   /**
    * Which direction does this object point (up is toward the server, down
    * is toward the client).
    */
   protected Direction dir;

   /** The unique id for the associated connection. */
   protected ConnID connID;

   /**
    * Initialize datapath related data structuresa and messages.  In 
    * particular, register all message types we intend to send.
    * @return No return value.
    */
   public static void initialize() {
      ConductorIO.registerMessages();
   }

   /**
    * Obtain a handle for a particular IOManager.  Since there are two
    * IOManagers per connection, both a connection ID and a direction must
    * be specified.
    * @param connID The ID of the connection we're interested in.
    * @param dir The direction, either up (toward the server) or down (toward 
    *            the client)
    * @return The specified IOManager, or none if one has not yet been created.
    */
   public static IOManager findIOManager(ConnID connID, Direction dir) {
      if (dir.isUp()) {
         return (IOManager) upList.get(connID);
      } else {
         return (IOManager) downList.get(connID);
      }
   }

   /**
    * Remove a particular IOManager from the list of active objects.  This 
    * method is used by an IOManager to remove itself when the associated 
    * connection has shut down.
    * @param connID The ID of the connection we're interested in.
    * @param dir The direction, either up (toward the server) or down (toward 
    *            the client)
    * @return No return value.
    */
   private static void removeFromList(ConnID connID, Direction dir) {
      if (dir.isUp()) {
         upList.remove(connID);
      } else {
         downList.remove(connID);
      }
   }

   /**
    * Add an IOManager to the list of active objects.  This method is used
    * by an IOManager during object creation.
    * @param iomgr The object to add.
    * @param connID The ID of the connection we're interested in.
    * @param dir The direction, either up (toward the server) or down (toward 
    *            the client)
    * @return No return value.
    */
   private static void addToList(IOManager iomgr, ConnID connID, 
                                 Direction dir) {
      if (dir.isUp()) {
         upList.put(connID, iomgr);
      } else {
         downList.put(connID, iomgr);
      }
   }

   /**
    * Handle a new connection from an adjacent Conductor node.  First,
    * a ConnectionInit message is obtained from the socket to determine
    * which IOManager to give it to.  If no IOManager exists, one is 
    * created.  The new socket is then established as the new input
    * socket for that manager.
    * @param s A socket for a newly established connection to an adjacent
    *          Conductor node.
    * @return No return value.
    * @see FMG.Conductor.dataflow.messages.ConnectionInit
    */
   public static void handleIncoming(Socket s) {
      ConnectionInit initMsg;
      try {
         /* do passive handshake */
         initMsg = ConnectionInit.getNewMessage(s);
      } catch (IOException e) {
         throw new RuntimeException("case not handled");
      }

      /* find existing IOManager */
      IOManager target = findIOManager(initMsg.connID, initMsg.dir.opposite());

      /* if not, create a new infrastructure for this connection */
      if (target == null) {
         target = new IOManager(initMsg.connID, initMsg.dir.opposite());
      }

      target.replaceInputSocket(s);
   }

   /**
    * This method is called on the server endpoint to establish a new 
    * connection to an application server.  An IOManager is created in
    * each direction.
    * @param sourceAddr The address of the client node.
    * @param sourcePort The client port number.
    * @param targetAddr The address of the server node.
    * @param targetPort The server port number.
    * @param id The id of this connection.
    * @return no return value.
    */
   public static void createRawServer(InetAddress sourceAddr, int sourcePort, 
                                      InetAddress targetAddr, int targetPort,
                                      ConnID id) {
      new IOManager(sourceAddr, sourcePort, targetAddr, targetPort, id);
   }

   /**
    * This method is called on the client endpoint when a connection has
    * been intercepted from a client application.  An IOManager is created
    * in each direction.
    * @param s The intecepted socket.
    * @param id The id of this connection.
    * @return No return value.
    */
   public static void createRawClient(Socket s, ConnID id) {
      new IOManager(s, id);
   }

   /**
    * Construct an IOManager that manages the connection with the client
    * application.  Note that the paired IOManager is also created in order
    * to match up the data paths between the two (one is the output to the 
    * other, and visa-versa).  It is assumed that the client node is not 
    * also the server node.
    * @param s The intecepted socket.
    * @param id The id of this connection.
    */
   private IOManager(Socket s, ConnID id) {
      upstreamBoundary = new UpstreamBoundary();
      downstreamBoundary = new DownstreamBoundary();

      /* creates IOManager in other direction */
      new IOManager(id, downstreamBoundary.pair(), upstreamBoundary.pair(),
                                                             Direction.up);
      this.dir = Direction.down;
      this.connID = id.duplicate();
      addToList(this, id, Direction.down);

      outputIO = new RawIO(s, id, upstreamBoundary, this);
   }

   /**
    * Construct an IOManager to manage the connection to the server endpoint.
    * Note that the paired IOmanager is also created to match up the data
    * paths between the two (one is the input to the other and visa-versa).
    * @param sourceAddr The address of the client node.
    * @param sourcePort The client port number.
    * @param targetAddr The address of the server node.
    * @param targetPort The server port number.
    * @param id The id of this connection.
    */
   private IOManager(InetAddress sourceAddr, int sourcePort, 
                     InetAddress destAddr, int destPort, ConnID id) {
      upstreamBoundary = new UpstreamBoundary();
      downstreamBoundary = new DownstreamBoundary();

      /* creates IOManager in other direction */
      new IOManager(id, downstreamBoundary.pair(), upstreamBoundary.pair(),
                                                            Direction.down);

      this.dir = Direction.up;
      this.connID = id.duplicate();
      addToList(this, id, Direction.up);

      outputIO = new RawIO(sourceAddr, sourcePort, destAddr, destPort, 
                           id, upstreamBoundary, this);
   }

   /**
    * Create an IOmanager that manages a connection with an adjacent 
    * Conductor node.  The paired IOManager is also created in order
    * to match up the data structures (one is an input to the other, and
    * visa-versa).
    * @param id The id of this connection.
    * @param dir The direction this IOManager is communicating (up is toward
    *            the server, down is toward the client).
    */
   private IOManager(ConnID id, Direction dir) {
      upstreamBoundary = new UpstreamBoundary();
      downstreamBoundary = new DownstreamBoundary();

      /* creates IOManager in other direction */
      new IOManager(id, downstreamBoundary.pair(), upstreamBoundary.pair(),
                                                           dir.opposite());

      this.dir = dir;
      this.connID = id.duplicate();

      addToList(this, id, dir);

      outputIO = new ConductorIO(connID, upstreamBoundary, dir, this);
   }

   /**
    * Create a pair to another IOManager.  This constructor is always called
    * from one of the others.
    * @param id The id of this connection.
    * @param upstreamBoundary The boundary to the outgoing data flow.
    * @param downstreamBoundary The boundary to the incoming data flow.
    * @param dir The direction this IOManager is communicating (up is toward
    *            the server, down is toward the client).
    */
   private IOManager(ConnID id, UpstreamBoundary upstreamBoundary,
                     DownstreamBoundary downstreamBoundary, Direction dir) {
      this.upstreamBoundary = upstreamBoundary;
      this.downstreamBoundary = downstreamBoundary;

      this.dir = dir;
      this.connID = id.duplicate();

      addToList(this, id, dir);

      outputIO = new ConductorIO(connID, upstreamBoundary, dir, this);
   }

   /**
    * Establish the given socket as the new socket for the inputIO.
    * @param s A newly connected socket form another Conductor node.
    * @return No return value.
    */
   private void replaceInputSocket(Socket s) {

      if ((inputIO instanceof RawIO) || (outputIO instanceof RawIO)) {
          throw new RuntimeException("This shouldn't happen");
      }

      if ((inputIO == null) && !((ConductorIO)outputIO).isConnected()) {
         makeInputIO(outputIO);
      } else if (((ConductorIO) inputIO).isConnected()) {
         makeInputIO(new ConductorIO(connID, upstreamBoundary, dir, this));
      }
      ((ConductorIO)inputIO).setSocket(s);
   }

   /**
    * Make the given IO object the manager of the input data flow.
    * The downstream boundary is set so that data read from the socket can
    * flow down the data stream.
    * @param io The object that will now be the input IO.
    * @return No return value.
    */
   public void makeInputIO(IO io) {
      if (inputIO != io) {
         inputIO = io;
         inputIO.setDownstreamBoundary(downstreamBoundary);
      }
   }

   /**
    * Forward a SwitchPlan object down the data path.  This method is called
    * on the client and server nodes to start plan installation in each
    * direction of data flow.
    * @param m The SwitchPlan message.
    * @return No return value.
    */
   public void forwardSwitchPlan(SwitchPlan m) {
      if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
         Debug.println("In IOManager:forwardSwitchPlan");
      }

      m.handleExit(outputIO);
      downstreamBoundary.putOneOut(m);
   }

   /**
    * This method is called by an IO object when a connection has failed.
    * The side of the break closest to the client will always trigger 
    * replanning.
    * @return No return value.
    */
   public void connectionFailed() {
System.out.println("Connection failed, triggering planning");
      if (dir.isUp()) {
         Path.findPath(connID).triggerPlanning();
      }
   }

   /**
    * This method is called as the path is being cleanly shut down to
    * cleanup local data structures, including removal of the IOManager 
    * itself.  On the client node, a planning path shutdown should also
    * be triggered.
    * @param shutdownPlanningPath True if the planning path should also be 
    *                             shut down.
    * @return No return value.
    */
   public void connectionEnded(boolean shutdownPlanningPath) {
      if (shutdownPlanningPath) {
         Path.findPath(connID).shutdownPath();
      }
      if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
         Debug.println("IOManager(" + dir + "): going away");
      }
      IAC.removeStreamIAC(connID);
      removeFromList(connID, dir);
   }

   /**
    * Dump a verbose listing of the objects in each datapath to the standard
    * output device.  This method should be used for debugging only!
    * @return No return value.
    */
   public static void dumpAllDatapaths() {
      boolean none = true;
      Enumeration e = downList.keys();
      while (e.hasMoreElements()) {
         IOManager manager = (IOManager) upList.get((ConnID) e.nextElement());
         // make sure it didn't get deleted
         if (manager != null) {
            System.out.println(">>>> " + manager.connID);
            System.out.print("downstream flow: ");
            manager.upstreamBoundary.printList();
            System.out.print("upstream flow:   ");
            manager.downstreamBoundary.printReverseList();
            System.out.println("");

            none = false;
         }
      }

      if (none) {
         System.out.println("None.");
      }
           
   }
}
