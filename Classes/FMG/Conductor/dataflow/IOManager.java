package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.planning.Path;
import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;

import java.util.*;
import java.net.*;
import java.io.*;

/* always created in pairs? */

public class IOManager {

   private static Hashtable upList = new Hashtable();
   private static Hashtable downList = new Hashtable();

   protected UpstreamBoundary upstreamBoundary;
   protected DownstreamBoundary downstreamBoundary;

   protected IO inputIO;
   protected IO outputIO;

   protected Direction dir;
   protected ConnID connID;

   public static void initialize() {
      ConductorIO.registerMessages();
   }

   public static IOManager findIOManager(ConnID connID, Direction dir) {
      if (dir.isUp()) {
         return (IOManager) upList.get(connID);
      } else {
         return (IOManager) downList.get(connID);
      }
   }

   private static void removeFromList(ConnID connID, Direction dir) {
      if (dir.isUp()) {
         upList.remove(connID);
      } else {
         downList.remove(connID);
      }
   }

   private static void addToList(IOManager iomgr, ConnID connID, 
                                 Direction dir) {
      if (dir.isUp()) {
         upList.put(connID, iomgr);
      } else {
         downList.put(connID, iomgr);
      }
   }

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

   public static void createRawServer(InetAddress sourceAddr, int sourcePort, 
                                      InetAddress targetAddr, int targetPort,
                                      ConnID id) {
      new IOManager(sourceAddr, sourcePort, targetAddr, targetPort, id);
   }

   public static void createRawClient(Socket s, ConnID id) {
      new IOManager(s, id);
   }

   /* create IOManager for the client endpoint */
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

   /* create IOManager for the server endpoint */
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

   /* create first internal (mid connection) IOManager */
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

   /* create second internal (mid connection) IOManager */
   private IOManager(ConnID id, UpstreamBoundary upstreamBoundary,
                     DownstreamBoundary downstreamBoundary, Direction dir) {
      this.upstreamBoundary = upstreamBoundary;
      this.downstreamBoundary = downstreamBoundary;

      this.dir = dir;
      this.connID = id.duplicate();

      addToList(this, id, dir);

      outputIO = new ConductorIO(connID, upstreamBoundary, dir, this);
   }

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

   public void makeInputIO(IO io) {
      if (inputIO != io) {
         inputIO = io;
         inputIO.setDownstreamBoundary(downstreamBoundary);
      }
   }

   public void forwardSwitchPlan(SwitchPlan m) {
      if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
         Debug.println("In IOManager:forwardSwitchPlan");
      }

      m.handleExit(outputIO);
      downstreamBoundary.putOneOut(m);
   }

   public void connectionFailed() {
System.out.println("Connection failed, triggering planning");
      if (dir.isUp()) {
         Path.findPath(connID).triggerPlanning();
      }
   }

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

   /* for debugging use only */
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
