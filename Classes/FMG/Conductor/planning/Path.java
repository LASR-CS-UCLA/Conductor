package FMG.Conductor.planning;

import java.util.*;
import java.net.*;
import java.io.IOException;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.comm.*;
import FMG.Conductor.planning.messages.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.dataflow.messages.SwitchPlan;

import FMG.Conductor.security.*;

// TODO: when a path dies, cancel outstanding timer events

public class Path implements Timeable {

   static final long UDP_TIMEOUT = 10000;  /* in millisec */

   static Hashtable pathList = new Hashtable();
   static Timer timer = Timer.createTimer();
   static PlanCommMgr commMgr;
   static NodeID localhost = NodeID.getNewLocalID();

   ConnID connID = new ConnID();
   NodeID source = new NodeID();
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

   SecurityBox sbox;        /* Security box */

   IOManager serverManager;

   public Path(ConnID connID, NodeID source, NodeID targetAddr, 
	       int targetPort) {
      this.connID.copy(connID);
      this.source.copy(source);
      this.targetAddr.copy(targetAddr);
      this.targetPort = targetPort;

      Debug.println(4, "The Path is:");
      Debug.println(4, "\tconnID="+connID.toString());
      Debug.println(4, "\tsource="+source.toString());
      Debug.println(4, "\ttargetAddr="+targetAddr.toString());
      Debug.println(4, "\ttargetPort="+targetPort);

      addPath(this);

      if (targetAddr.equals(localhost)) {
         // i'm the planner
         isPlannerNode = true;
         planner = new Planner(connID);

         // connect to server
         IOManager.createRawServer(targetAddr.getAddress(), targetPort, 
                                   this.connID);
         serverManager = IOManager.findIOManager(this.connID, Direction.up);
      } else {
         commMgr.seekPath(connID, source, targetAddr, targetPort);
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

   public synchronized void handleMessage(PlanningMessage m) {
/*
 * TODO: should we instead just send a messag to the message object which
 * tells it to call the appropriate method call on this path?
 * Could even take this further and never even call handleMessage ... CommIn
 * can just determine the right path and call a message method.
 */

      Debug.println(2, "Path: handling " + m);

      if (m instanceof RootStartup) {
         m.recycle();
         isRootNode = true;
         try {
	    PlanningInfo pi = new PlanningInfo(localhost);
	    SecSpecifier ss = SecSpecifier.determineSecurity(
		 localhost.getAddress(), targetAddr.getAddress(),
		 targetPort);
	    Debug.println(2, "SecSpecifier for this session is:\n"+ss.toString());
	    /* instantiate a security box */
	    if ( sbox == null )
	      sbox = new SecurityBox(ss);
	    
            sendS((Message)SecPlanningInfo.getNewMessage(connID, pi, sbox));
            sendS((Message)PlanningDone.getNewMessage(connID));
         } catch (MessageFlowClosed e) {
            Debug.println(1, "Plan path to server is closed!!!");
            pendingFromC.enqueue(m);
         }
	 Debug.println(4, "RootStartup handling is done");
      } else if (m instanceof PathRequest) {

         /* record identity of previous node */
         prevNode.copy(((PathRequest)m).prevNode);

	 /* Should I add? */
	 m.recycle();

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

	 Debug.println(4, "PathRequest handling is done");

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
	 Debug.println(4, "PlanPathInitMessage handling is done");
      } else if (m instanceof SecPlanningInfo) {
	 if ( sbox == null )
	   /* instantiate a security box */
	   sbox = new SecurityBox(((SecPlanningInfo)m).getSecSpecifier());

         if (isPlannerNode) {
	   // TODO: expand planning info beyond node id

	   sbox.collectSecPlanningInfo((SecPlanningInfo)m);
	   m.recycle();
	 } else {
	    sbox.updateSecPlanningInfo((SecPlanningInfo)m);
	    // forward info to planner
            try {
               sendS(m);
            } catch (MessageFlowClosed e) {
               Debug.println(1, "Plan path to server is closed!!!");
               pendingFromC.enqueue(m);
            }
         }
	 Debug.println(4, "SecPlanningInfo handling is done");
      } else if (m instanceof PlanningDone) {
         if (isPlannerNode) {
            m.recycle();
            // complete and distribute plan
	    Enumeration vpi = sbox.retrieveAllPlanningInfo();
	    planner.update(vpi);
            handleMessage(planner.formulateSecPlan(sbox));
         } else {
            try {
               // send local info and forward done message
	       PlanningInfo pi = new PlanningInfo(localhost);
	       sendS((Message)SecPlanningInfo.getNewMessage(connID, pi, sbox));
               sendS(m);
            } catch (MessageFlowClosed e) {
// TODO: what if the first works, but the second fails?
               Debug.println(1, "Plan path to server is closed!!!");
               pendingFromC.enqueue(m);
            }
         }
	 Debug.println(4, "PlanningDone handling is done");
      } else if (m instanceof SecPlanDistro) {

	 sbox.updateSecPlanDistro((SecPlanDistro)m);

         // forward to the next node
         if (! isRootNode) {
            try {
               sendC(m);
            } catch (MessageFlowClosed e) {
               Debug.println(1, "Plan path to client is closed!!");
               pendingFromS.enqueue(m);
            }
         } else {
	    if ( !sbox.verifyStrategy((SecPlanDistro)m)) {
	       System.err.println("The authentication strategy is inconsistent!");
	       System.err.println(" ---  Possibly a security attack ---");
	       System.exit(1);
	       //TODO: should notify other conductors since they may
	       //      already installed corrupted plans, or just don't
	       //      start data flow
	    }
	 }

	 // get session key
	 sbox.findSessionKey((SecPlanDistro)m);

	 // get plan
	 PlanDistro pd = sbox.retrievePlanDistro((SecPlanDistro)m, isPlannerNode);
  
	 // as long as we're not re-handling, install this plan
         if ((currentPlan == null) || 
             (currentPlan.version != pd.version )) {  
            // install plan locally
            setCurrentPlan(pd);

            if (isPlannerNode) {
               // tell data path to switch plans
               serverManager.forwardSwitchPlan(
                       SwitchPlan.getNewMessage(connID, pd.version));
            }
         }

	 if ( isRootNode ) {
	   m.recycle();
	 }

	 // TODO: Handling the case when client does selection or key creation
	 Debug.println(4, "SecPlanDistro handling is done");
      }
   }

   // install a new plan on the path
   protected synchronized void setCurrentPlan(PlanDistro plan) {
      // let go of the old plan
      if (currentPlan!=null) {
	// currentPlan.recycle();  // currentPlan is not from recycler now!!!!!
      }

      // install this plan as the new one
      currentPlan = plan;
      //   currentPlan.retain();      // Same reason?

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
      // currentPlan.retain();

      return currentPlan;
   }

   public void updateInputStream(DataFlowInputStream  dfis) {
     if ( sbox != null ) 
	 sbox.updateInputStream(dfis, isPlannerNode);
     else {
         System.err.println("Security Box is null when update input stream");
	 System.exit(1);
     }
   }

   public void updateOutputStream(DataFlowOutputStream dfos) {
     if ( sbox != null ) 
	 sbox.updateOutputStream(dfos, isPlannerNode);
     else {
         System.err.println("Security Box is null when update output stream");
	 System.exit(1);
     }
   }


}
