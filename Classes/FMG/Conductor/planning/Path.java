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

public class Path extends Job implements Timeable {

   static final long UDP_TIMEOUT = 10000;  /* in millisec */

   /* static info for Path class */
   static Hashtable pathList = new Hashtable();
   static Timer timer = Timer.createTimer();
   static PlanCommMgr commMgr;
   static NodeID localhost = NodeID.getNewLocalID();
   static EnvMonitor envMonitor = new EnvMonitor();

   /* info about this connection */
   ConnID connID = new ConnID();
   NodeID sourceAddr = new NodeID();
   int sourcePort;
   NodeID targetAddr = new NodeID();
   int targetPort;

   /* communication mechanisms */
   PlanComm outC;       /* outbound comm -> client */
   PlanComm outS;       /* outbound comm -> server */

   /* new messages, yet to be processed */
   MessageSync incoming = new MessageSync();
   /* messages which can't be processed until outC!=null */
   MessageQueue pendingOutC = new MessageQueue(); 
   /* messages which can't be processed until outS!=null */
   MessageQueue pendingOutS = new MessageQueue();

   /* structures for path operations */
   Planner planner;
   PlanDistro currentPlan;
   IOManager serverManager;
   NodeID prevNode = new NodeID();
   NodeID nextNode = new NodeID();
   boolean isRootNode = false;
   boolean isPlannerNode = false;
   boolean pathRequestOutstanding = false;

   public Path(ConnID connID, NodeID sourceAddr, int sourcePort, 
                              NodeID targetAddr, int targetPort) {
      this.connID.copy(connID);
      this.sourceAddr.copy(sourceAddr);
      this.sourcePort = sourcePort;
      this.targetAddr.copy(targetAddr);
      this.targetPort = targetPort;

      addPath(this);

      if (sourceAddr.equals(localhost)) {
         isRootNode = true;
      }

      if (targetAddr.equals(localhost)) {
         // i'm the planner
         isPlannerNode = true;
         planner = Planner.getPlanner(connID);

         // connect to server
         IOManager.createRawServer(sourceAddr.getAddress(), sourcePort, 
                                   targetAddr.getAddress(), targetPort, 
                                   this.connID);
         serverManager = IOManager.findIOManager(this.connID, Direction.up);
      }

      // Start thread to process messages
      ThreadRecycler.startNewJob(this, Thread.MIN_PRIORITY + 1);
   }

   public static void setEnvMonitor(EnvMonitor newMonitor) {
      envMonitor = newMonitor;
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

   protected boolean sendC(PlanningMessage m) {
      if (outC == null) {
         return false;
      }

      try {
         outC.sendMessage(m);
         return true;
      } catch (IOException e) {
         outC = null;
         return false;
      }
   }

   protected boolean sendS(PlanningMessage m) {
      try {
         if (outS!=null) {
            outS.sendMessage(m);
            return true;
         }
      } catch (IOException e) {
         outS = null;
      }

      if (Debug.level > Debug.PATH_OPEN_CLOSE) {
         Debug.println("Plan path to server is closed!!!");
      }

      requestPath(false);

      return false;
   }

   // Cause init message to be sent to next node along path,
   // and set a timeout in case it's lost.
   protected void requestPath(boolean force) {
      if (force || !pathRequestOutstanding) {
         commMgr.seekPath(connID, sourceAddr, sourcePort, 
                                  targetAddr, targetPort);
         timer.signalAfter(UDP_TIMEOUT, this);
         pathRequestOutstanding = true;
      }
   }

   public synchronized void timeExpired() {
      if (!pathRequestOutstanding) {
         return;
      }

      if (Debug.level > Debug.PATH_OPEN_CLOSE) {
         Debug.println("Timer expired, retransmitting PathRequest");
      }

      requestPath(true);
   }

   public void triggerPlanning() {
      handleMessage(TriggerPlanning.getNewMessage(connID));
   }

   public synchronized void handleMessage(PlanningMessage m) {
      try {
         incoming.putMessage(m);
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }

   public void run() {
      try {
         while (true) {
            processMessage((PlanningMessage) incoming.getMessage());
         }
      } catch (InterruptedException e) {
         throw new RuntimeException("This shouldn't happen");
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }

   public void processMessage(PlanningMessage m) {

      if (Debug.level > Debug.PATH_DATA) {
         Debug.println("Path: handling " + m);
      }
      
      if (m instanceof TriggerPlanning) {

         if (isRootNode) {
            m.recycle();

            if (isPlannerNode) {
               throw new RuntimeException("Not implemented");
            }

            // Start planning
            processMessage(PlanningDone.getNewMessage(connID));
         } else {  /* not the root node */
            // Forward to the next node toward the client
            if (! sendC(m)) {
               m.recycle();
               // just drop the message, somone else will trigger planning
            }
         }
      } else if (m instanceof PathRequest) {
         /* record identity of previous node */
         prevNode.copy(((PathRequest)m).prevNode);

         m.recycle();

         // if we don't have an outgoing path, establish one now
         if ((outS == null) && !isPlannerNode) {
            requestPath(false);
         }

         /* get the queue for existing or new connection to prev node */
         outC = commMgr.getCommObj(prevNode);

         /* send init to that prev node */
         PlanPathInit ppi = PlanPathInit.getNewMessage(connID, localhost);
         if (sendC(ppi)) {

            // put pending messages back into the queue for processing
            try {
               while (!pendingOutC.isEmpty()) {
                  incoming.putMessage(pendingOutC.dequeue());
               }
            } catch (MessageFlowClosed e) {
               throw new RuntimeException("This shouldn't happen");
            }
         } else {
            // we failed, so wait for another init to try again
            ppi.recycle();
         }

      } else if (m instanceof PlanPathInit) {
         /* record the identity of the next node */
         nextNode.copy(((PlanPathInit) m).nextNode);

         m.recycle();

         /* record the approriate comm object */
         outS = commMgr.lookupCommObj(nextNode);
         pathRequestOutstanding = false;

         // put pending messages back into the queue for processing
         try {
            while (!pendingOutS.isEmpty()) {
               incoming.putMessage(pendingOutS.dequeue());
            }
         } catch (MessageFlowClosed e) {
            throw new RuntimeException("This shouldn't happen");
         }
      } else if (m instanceof PlanningInfo) {

         if (isPlannerNode) {

            // TODO: expand planning info beyond node id
            planner.addInfo((PlanningInfo) m);
            m.recycle();
         } else {
            // forward info to planner
            if (! sendS(m)) {
               pendingOutS.enqueue(m);
            }
         }
      } else if (m instanceof PlanningDone) {

         PlanningInfo localInfo = 
                         envMonitor.getLocalInfo(connID, localhost, 
                                                 prevNode, nextNode, 
                                                 isPlannerNode, isRootNode);
         if (isPlannerNode) {
            m.recycle();

            // complete and distribute plan
            planner.addInfo(localInfo);
            processMessage(planner.formulatePlan());
         } else {
            if (!sendS(localInfo)) {
               localInfo.recycle();
               pendingOutS.enqueue(m);
               return;
            }
            if (!sendS(m)) {
               pendingOutS.enqueue(m);
               return;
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
            if (!sendC(m)) {
               pendingOutC.enqueue(m);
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
