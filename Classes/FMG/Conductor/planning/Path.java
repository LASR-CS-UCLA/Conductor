package FMG.Conductor.planning;

import java.util.Hashtable;
import java.net.*;
import java.io.IOException;

import FMG.Conductor.util.*;
import FMG.Conductor.planning.comm.*;
import FMG.Conductor.planning.messages.*;

public class Path implements Timeable {

   static final long UDP_TIMEOUT = 10000;  /* in millisec */

   static Hashtable pathList = new Hashtable();
   static PathFinder pathFinder = new PathFinder();
   static Timer timer = Timer.createTimer();
   static PlanCommMgr commMgr;
   static InetAddress localhost;

   PathID pathID;
   InetAddress source;
   InetAddress targetAddr;
   int targetPort;
   MessageQueue CmQ;       /* outbound queue -> client */
   MessageQueue SmQ;       /* outbound queue -> server */
   InetAddress prevNode;
   InetAddress nextNode;

   boolean isRootNode = false;
   boolean isPlannerNode = false;
   boolean connected = false;  /* connected to next node */

   static {
      try {
         localhost = InetAddress.getLocalHost();
      } catch (UnknownHostException e) {
         System.err.println("Couldn't get local host address: " + e);
         System.exit(1);
      }
   }

   public Path(PathID pathID, InetAddress source, InetAddress targetAddr, 
                                 int targetPort) {
      if (targetAddr.equals(localhost)) {
         // TODO: establish local connection here
         isPlannerNode = true;
      } else {
         try {
            // TODO: should this be done through the comm mgr?
            pathFinder.sendPathRequest(pathID, source, targetAddr, 
                                       targetPort);
            timer.signalAfter(UDP_TIMEOUT, this);
         } catch (IOException e) {
            System.err.println("Exception sending path request: " + e);
            System.exit(1);
         }
      }

      this.source = source;
      this.pathID = pathID;
      this.targetAddr = targetAddr;
      this.targetPort = targetPort;

      addPath(this);
   }

   public static void setPlanCommMgr(PlanCommMgr pcm) {
      commMgr = pcm;
   }

   private static synchronized void addPath(Path path) {
      pathList.put(path.pathID, path);
   }

   public static synchronized Path findPath(PathID pathID) {
      return (Path) pathList.get(pathID);
   }

   protected void sendC(PlanningMessage m) {
      if (CmQ == null) {
/* If this creates a new connection, is this the right thing to do here? */
         CmQ = commMgr.getOutboundQueue(prevNode);
      }

      try {
         CmQ.enqueue(m);
      } catch (PathClosed e) {
         CmQ = null;
      }
   }

   public synchronized void timeExpired() {
       if (connected) {
          return;
       }

       try {
          pathFinder.sendPathRequest(pathID, source, targetAddr, targetPort);
       } catch (IOException e) {
          System.err.println("Exception sending path request: " + e);
          System.exit(1);
       }
       timer.signalAfter(UDP_TIMEOUT, this);
   }

   public synchronized void setRoot() {
      isRootNode = true;
   }

   public synchronized void handleMessage(PlanningMessage m) {
      if (m instanceof PathRequest) {
         prevNode = ((PathRequest)m).prevNode;
         sendC(new PlanPathInitMessage(pathID, localhost));
      } else if (m instanceof PlanPathInitMessage) {
System.out.println("Got connected");
         connected = true;
         nextNode = ((PlanPathInitMessage) m).nextNode;
         SmQ = commMgr.getOutboundQueue(nextNode);
      }
   }
}
