package FMG.Conductor.planning;

import java.util.*;
import java.net.*;
import java.io.IOException;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.comm.*;
import FMG.Conductor.planning.messages.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.SwitchPlan;

// TODO: when a path dies, cancel outstanding timer events

public class Path implements Timeable {

   static final long UDP_TIMEOUT = 10000;  /* in millisec */

   static Hashtable pathList = new Hashtable();
   static Timer timer = Timer.createTimer();
   static PlanCommMgr commMgr;
   static NodeID localhost = NodeID.getNewLocalID();

   ConnID connID = new ConnID();
   NodeID sourceAddr = new NodeID();
   int sourcePort;
   NodeID targetAddr = new NodeID();
   int targetPort;
   MessageSync outCQ;       /* outbound queue -> client */
   MessageSync outSQ;       /* outbound queue -> server */
   NodeID prevNode = new NodeID();
   NodeID nextNode = new NodeID();
   MessageQueue pendingFromC=new MessageQueue(); /* delayed msgs from client */
   MessageQueue pendingFromS=new MessageQueue(); /* delayed msgs from server */

   boolean isRootNode = false;
   boolean isPlannerNode = false;

   Planner planner;

   PlanDistro currentPlan;

   IOManager serverManager;

   public Path(ConnID connID, NodeID sourceAddr, int sourcePort, 
                              NodeID targetAddr, int targetPort) {
      this.connID.copy(connID);
      this.sourceAddr.copy(sourceAddr);
      this.sourcePort = sourcePort;
      this.targetAddr.copy(targetAddr);
      this.targetPort = targetPort;

      addPath(this);

      if (targetAddr.equals(localhost)) {
         // i'm the planner
         isPlannerNode = true;
         planner = new Planner(connID);

         // connect to server
         IOManager.createRawServer(sourceAddr.getAddress(), sourcePort, 
                                   targetAddr.getAddress(), targetPort, 
                                   this.connID);
         serverManager = IOManager.findIOManager(this.connID, Direction.up);
      } else {
         commMgr.seekPath(connID, sourceAddr, sourcePort, 
                                  targetAddr, targetPort);
         timer.signalAfter(UDP_TIMEOUT, this);
      }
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
         commMgr.seekPath(connID, sourceAddr, sourcePort, 
                                  targetAddr, targetPort);
         timer.signalAfter(UDP_TIMEOUT, this);
         throw e;
      }
   }

   public synchronized void timeExpired() {
       if (outSQ != null) {
          return;
       }

       commMgr.seekPath(connID, sourceAddr, sourcePort, 
                                targetAddr, targetPort);
       timer.signalAfter(UDP_TIMEOUT, this);
   }

   public synchronized void handleMessage(PlanningMessage m) {
/*
 * TODO: should we instead just send a messag to the message object which
 * tells it to call the appropriate method call on this path?
 * Could even take this further and never even call handleMessage ... CommIn
 * can just determine the right path and call a message method.
 */

      if (Debug.level > Debug.PATH_RECEIVED) {
         Debug.println("Path: handling " + m);
      }

      if (m instanceof RootStartup) {
         m.recycle();
         isRootNode = true;
         try {
            sendS(PlanningInfo.getNewMessage(connID, localhost));
            sendS(PlanningDone.getNewMessage(connID));
         } catch (MessageFlowClosed e) {
            if (Debug.level > Debug.PATH_CLOSED) {
               Debug.println("Plan path to server is closed!!!");
            }
            pendingFromC.enqueue(m);
         }
      } else if (m instanceof PathRequest) {

         /* record identity of previous node */
         prevNode.copy(((PathRequest)m).prevNode);

         /* get the queue for existing or new connection to prev node */
         outCQ = commMgr.getOutboundQueue(prevNode);

         /* send init to that prev node */
         try {
            sendC(PlanPathInitMessage.getNewMessage(connID, localhost));

            // handle pending messages
            while (!pendingFromS.isEmpty()) {
               handleMessage((PlanningMessage) pendingFromS.dequeue());
            }
         } catch (MessageFlowClosed e) {}

      } else if (m instanceof PlanPathInitMessage) {
         m.recycle();

         /* record the identity of the next node */
         nextNode = ((PlanPathInitMessage) m).nextNode;

         /* record the approriate queue */
         outSQ = commMgr.getOutboundQueue(nextNode);

         // handle pending messages
         while (!pendingFromC.isEmpty()) {
            handleMessage((PlanningMessage) pendingFromC.dequeue());
         }
      } else if (m instanceof PlanningInfo) {
         if (isPlannerNode) {

            // TODO: expand planning info beyond node id
            planner.addInfo(((PlanningInfo) m).node);
            m.recycle();
         } else {
            // forward info to planner
            try {
               sendS(m);
            } catch (MessageFlowClosed e) {
               if (Debug.level > Debug.PATH_CLOSED) {
                  Debug.println("Plan path to server is closed!!!");
               }
               pendingFromC.enqueue(m);
            }
         }
      } else if (m instanceof PlanningDone) {
         if (isPlannerNode) {
            m.recycle();

            // complete and distribute plan
            planner.addInfo(localhost);
            handleMessage(planner.formulatePlan());
         } else {
            try {
               // send local info and forward done message
               sendS(PlanningInfo.getNewMessage(connID, localhost));
               sendS(m);
            } catch (MessageFlowClosed e) {
// TODO: what if the first works, but the second fails?
               if (Debug.level > Debug.PATH_CLOSED) {
                  Debug.println("Plan path to server is closed!!!");
               }
               pendingFromC.enqueue(m);
            }
         }
      } else if (m instanceof PlanDistro) {

         // as long as we're not re-handling, install this plan
         if ((currentPlan == null) || 
             (currentPlan.version != ((PlanDistro) m).version)) {  
            // install plan locally
            setCurrentPlan((PlanDistro) m);

            if (isPlannerNode) {
               // tell data path to switch plans
               serverManager.forwardSwitchPlan(
                       SwitchPlan.getNewMessage(connID, 
                                                ((PlanDistro) m).version));
            }
         }

         // forward to the next node
         if (! isRootNode) {
            try {
               sendC(m);
            } catch (MessageFlowClosed e) {
               if (Debug.level > Debug.PATH_CLOSED) {
                  Debug.println("Plan path to server is closed!!!");
               }
               pendingFromS.enqueue(m);
            }
         }
      }
   }

   // install a new plan on the path
   protected synchronized void setCurrentPlan(PlanDistro plan) {
      // let go of the old plan
      if (currentPlan!=null) {
         currentPlan.recycle();
      }

      // install this plan as the new one
      currentPlan = plan;
      currentPlan.retain();

      // notify any waiting threads
      notifyAll();
   }

   // wait for a plan with this version number, and return it
   public synchronized PlanDistro getPlan(int version) {
      while ((currentPlan == null) || (currentPlan.version != version)) {
         try {
            wait();
         } catch (InterruptedException e) {}
      }

      // Prevent this message from being re-used until the caller is done
      currentPlan.retain();

      return currentPlan;
   }
}
