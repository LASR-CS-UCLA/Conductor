package FMG.Conductor.planning;

import java.util.*;
import java.net.*;
import java.io.IOException;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.comm.*;
import FMG.Conductor.planning.messages.*;
import FMG.Conductor.dataflow.*;

public class Path implements Timeable {

   static final long UDP_TIMEOUT = 10000;  /* in millisec */

   static Hashtable pathList = new Hashtable();
   static Timer timer = Timer.createTimer();
   static PlanCommMgr commMgr;
   static InetAddress localhost;
   static DataCommMgr dcm = DataCommMgr.getDataCommMgr();

   ConnID connID;
   InetAddress source;
   InetAddress targetAddr;
   int targetPort;
   MessageSync outCQ;       /* outbound queue -> client */
   MessageSync outSQ;       /* outbound queue -> server */
   InetAddress prevNode;
   InetAddress nextNode;
   MessageQueue pendingFromC=new MessageQueue(); /* delayed msgs from client */
   MessageQueue pendingFromS=new MessageQueue(); /* delayed msgs from server */

   boolean isRootNode = false;
   boolean isPlannerNode = false;

   PlanDistro plan;          /* plan being formulated by planner */

   static {
      try {
         localhost = InetAddress.getLocalHost();
      } catch (UnknownHostException e) {
         throw new RuntimeException("Couldn't get local host address: " + e);
      }
   }

   public Path(ConnID connID, InetAddress source, InetAddress targetAddr, 
                                 int targetPort) {
      if (targetAddr.equals(localhost)) {
         // establish local connection
         Flow.createIfNeeded(connID);
         dcm.connectToRaw(connID, targetAddr, targetPort);

         // i'm the planner
         isPlannerNode = true;
      } else {
         commMgr.seekPath(connID, source, targetAddr, targetPort);
         timer.signalAfter(UDP_TIMEOUT, this);
      }

      this.source = source;
      this.connID = connID;
      this.targetAddr = targetAddr;
      this.targetPort = targetPort;

      addPath(this);
   }

   public static void setPlanCommMgr(PlanCommMgr pcm) {
      commMgr = pcm;
   }

   private static synchronized void addPath(Path path) {
      pathList.put(path.connID, path);
   }

   public static synchronized Path findPath(ConnID connID) {
      return (Path) pathList.get(connID);
   }

   protected void sendC(Message m) throws MessageFlowClosed {
      if (outCQ == null) {
         throw new MessageFlowClosed("Attempted send with no connection");
      }

      try {
         outCQ.putMessage(m);
      } catch (MessageFlowClosed e) {
         outCQ = null;
         throw e;
      }
   }

   protected void sendS(Message m) throws MessageFlowClosed {
      if (outSQ == null) {
         throw new MessageFlowClosed("Attempted send with no connection");
      }

      try {
         outSQ.putMessage(m);
      } catch (MessageFlowClosed e) {
         outSQ = null;
         commMgr.seekPath(connID, source, targetAddr, targetPort);
         timer.signalAfter(UDP_TIMEOUT, this);
         throw e;
      }
   }

   public synchronized void timeExpired() {
       if (outSQ != null) {
          return;
       }

       commMgr.seekPath(connID, source, targetAddr, targetPort);
       timer.signalAfter(UDP_TIMEOUT, this);
   }

   public synchronized void handleMessage(Message m) {
/*
 * TODO: should we instead just send a messag to the message object which
 * tells it to call the appropriate method call on this path?
 * Could even take this further and never even call handleMessage ... CommIn
 * can just determine the right path and call a message method.
 */
      if (m instanceof RootStartup) {
         System.out.println("Path: Doing root startup");
         isRootNode = true;
         try {
            sendS(new PlanningInfo(connID, localhost));
            sendS(new PlanningDone(connID));
         } catch (MessageFlowClosed e) {
            pendingFromC.enqueue(m);
         }
      } else if (m instanceof PathRequest) {
         System.out.println("Path: got path request");

         /* record identity of previous node */
         prevNode = ((PathRequest)m).prevNode;

         /* get the queue for existing or new connection to prev node */
         outCQ = commMgr.getOutboundQueue(prevNode);

         /* send init to that prev node */
         try {
            sendC(new PlanPathInitMessage(connID, localhost));

            // handle pending messages
            while (!pendingFromS.isEmpty()) {
               handleMessage(pendingFromS.dequeue());
            }
         } catch (MessageFlowClosed e) {}

      } else if (m instanceof PlanPathInitMessage) {
         System.out.println("Path: got path init (connected)");

         /* record the identity of the next node */
         nextNode = ((PlanPathInitMessage) m).nextNode;

         /* record the approriate queue */
         outSQ = commMgr.getOutboundQueue(nextNode);

         // handle pending messages
         while (!pendingFromC.isEmpty()) {
            handleMessage(pendingFromC.dequeue());
         }
      } else if (m instanceof PlanningInfo) {
         System.out.println("Path: got planning info");
         if (isPlannerNode) {
            // add info toward plan
            if (plan == null) {
               plan = new PlanDistro(connID);
            }
            plan.addNode(((PlanningInfo) m).node);
         } else {
            // forward info to planner
            try {
               sendS(m);
            } catch (MessageFlowClosed e) {
               pendingFromC.enqueue(m);
            }
         }
      } else if (m instanceof PlanningDone) {
         System.out.println("Path: got planning done");
         try {
            if (isPlannerNode) {
               // complete and distribute plan
               plan.addNode(localhost);
               System.out.println("Planner sending plan");
               sendC(plan);
               plan = null;
            } else {
               // send local info and forward done message
               sendS(new PlanningInfo(connID, localhost));
               sendS(m);
            }
         } catch (MessageFlowClosed e) {
            pendingFromC.enqueue(m);
         }
      } else if (m instanceof PlanDistro) {
         System.out.println("Path: got plan distro");
         if (! isRootNode) {
            try {
               sendC(m);
            } catch (MessageFlowClosed e) {
               pendingFromS.enqueue(m);
            }
         }

         PlanDistro plan = (PlanDistro) m;

         // create and/or hook up data handler
         Flow.createIfNeeded(plan.connID);
         Enumeration nodes = plan.getNodes();
         while (nodes.hasMoreElements() && 
                ! ((InetAddress) nodes.nextElement()).equals(localhost)) { }
         if (nodes.hasMoreElements()) {
            InetAddress nextNode = (InetAddress) nodes.nextElement();
            dcm.connectTo(plan.connID, nextNode);
         } else {
            System.out.println("Couldn't get next node from plan");
         }
      }
   }
}
