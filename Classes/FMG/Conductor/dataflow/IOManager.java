package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.planning.Path;
import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;

import java.util.Hashtable;
import java.net.*;
import java.io.*;

public class IOManager {

   private static Hashtable upList = new Hashtable();
   private static Hashtable downList = new Hashtable();

   protected Endpoint inputEndpoint;
   protected Endpoint outputEndpoint;
   protected Lock inputLock;
   protected Lock outputLock;

   protected IO inputIO;
   protected IO outputIO;

   protected Direction dir;
   protected ConnID connID;

   public static IOManager findIOManager(ConnID connID, Direction dir) {
      if (dir.isUp()) {
         return (IOManager) upList.get(connID);
      } else {
         return (IOManager) downList.get(connID);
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
      setupNewDatapath();

      /* creates IOManager in other direction */
      new IOManager(id, 
                    (Endpoint) outputEndpoint.next(Direction.up), 
                         new Lock(outputLock),
                    (Endpoint) inputEndpoint.next(Direction.down), 
                         new Lock(inputLock),
                    Direction.up);

      this.dir = Direction.down;
      this.connID = id.duplicate();
      addToList(this, id, Direction.down);

      outputIO = new RawIO(s, id, outputEndpoint, outputLock, this);
   }

   /* create IOManager for the server endpoint */
   private IOManager(InetAddress sourceAddr, int sourcePort, 
                     InetAddress destAddr, int destPort, ConnID id) {
      setupNewDatapath();

      /* creates IOManager in other direction */
      new IOManager(id, 
                    (Endpoint) outputEndpoint.next(Direction.up), 
                         new Lock(outputLock), 
                    (Endpoint) inputEndpoint.next(Direction.down),  
                         new Lock(inputLock), 
                    Direction.down);

      this.dir = Direction.up;
      this.connID = id.duplicate();
      addToList(this, id, Direction.up);

      outputIO = new RawIO(sourceAddr, sourcePort, destAddr, destPort, 
                           id, outputEndpoint, outputLock, this);
   }

   /* create first internal (mid connection) IOManager */
   private IOManager(ConnID id, Direction dir) {
      setupNewDatapath();

      /* creates IOManager in other direction */
      new IOManager(id, 
                    (Endpoint) outputEndpoint.next(Direction.up), 
                        new Lock(outputLock), 
                    (Endpoint) inputEndpoint.next(Direction.down),  
                        new Lock(inputLock), 
                    dir.opposite());

      this.dir = dir;
      this.connID = id.duplicate();

      addToList(this, id, dir);

      outputIO = new ConductorIO(connID, outputEndpoint, outputLock, 
                                 dir, this);
   }

   /* create second internal (mid connection) IOManager */
   private IOManager(ConnID id, Endpoint inputEndpoint, Lock inputLock, 
                     Endpoint outputEndpoint, Lock outputLock, Direction dir) {
      this.inputEndpoint = inputEndpoint;
      this.inputLock = inputLock;
      this.outputEndpoint = outputEndpoint;
      this.outputLock = outputLock;

      this.dir = dir;
      this.connID = id.duplicate();

      addToList(this, id, dir);

      outputIO = new ConductorIO(connID, outputEndpoint, outputLock, 
                                 dir, this);
   }

   private void setupNewDatapath() {
      Endpoint otherEnd;

      /* create the local locks */
      inputLock = new Lock();
      outputLock = new Lock();

      /* create the flow toward this endpoint */
      inputEndpoint = new Endpoint(Direction.up);
      otherEnd = new Endpoint(inputEndpoint);

      /* create the flow away from this endpoint */
      outputEndpoint = new Endpoint(Direction.down);
      otherEnd = new Endpoint(outputEndpoint);
   }

   private void replaceInputSocket(Socket s) {

      if ((inputIO instanceof RawIO) || (outputIO instanceof RawIO)) {
          throw new RuntimeException("This shouldn't happen");
      }

      if ((inputIO == null) && !((ConductorIO)outputIO).isConnected()) {
         makeInputIO(outputIO);
      } else if (((ConductorIO) inputIO).isConnected()) {
Debug.println("###########################################");
         makeInputIO(new ConductorIO(connID, inputEndpoint, inputLock, 
                                     dir, this));
      }
      ((ConductorIO)inputIO).setSocket(s);
   }

   public void makeInputIO(IO io) {
      if (inputIO != io) {
         inputIO = io;
         inputIO.setInputEndpoint(inputEndpoint, inputLock);
      }
   }

   public void forwardSwitchPlan(SwitchPlan m) {
      if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
         Debug.println("In IOManager:forwardSwitchPlan");
      }

      try {
         inputLock.lock();
      } catch (InterruptedException e) {
         throw new RuntimeException("Case not handled");
      }
      inputEndpoint.insert(m, Direction.down);
      if (inputIO == null) {
         makeInputIO(outputIO);
      }
      inputLock.notifyMonitors();
      inputLock.unlock();
   }

   public void connectionFailed() {
      if (dir.isUp()) {
         Path.findPath(connID).triggerPlanning();
      }
   }
}
