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
   static Timer timer = Timer.createTimer();
   static PlanCommMgr commMgr;
   static InetAddress localhost;

   PathID pathID;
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
         commMgr.seekPath(pathID, source, targetAddr, targetPort);
         timer.signalAfter(UDP_TIMEOUT, this);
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

   protected void sendC(PlanningMessage m) throws PathClosed {
      if (outCQ == null) {
         throw new PathClosed("Attempted send with no connection");
      }

      try {
         outCQ.putMessage(m);
      } catch (PathClosed e) {
         outCQ = null;
         throw e;
      }
   }

   protected void sendS(PlanningMessage m) throws PathClosed {
      if (outSQ == null) {
         throw new PathClosed("Attempted send with no connection");
      }

      try {
         outSQ.putMessage(m);
      } catch (PathClosed e) {
         outSQ = null;
         commMgr.seekPath(pathID, source, targetAddr, targetPort);
         timer.signalAfter(UDP_TIMEOUT, this);
         throw e;
      }
   }

   public synchronized void timeExpired() {
       if (outSQ != null) {
          return;
       }

       commMgr.seekPath(pathID, source, targetAddr, targetPort);
       timer.signalAfter(UDP_TIMEOUT, this);
   }

   public synchronized void handleMessage(PlanningMessage m) {
/*
 * TODO: should we instead just send a messag to the message object which
 * tells it to call the appropriate method call on this path?
 * Could even take this further and never even call handleMessage ... CommIn
 * can just determine the right path and call a message method.
 */
System.out.println("Handling message type " + m.getClass().getName());
      if (m instanceof RootStartup) {
System.out.println("Doing root startup");
         isRootNode = true;
         try {
            sendS(new PlanningInfo(pathID, localhost));
            sendS(new PlanningDone(pathID));
         } catch (PathClosed e) {
            pendingFromC.enqueue(m);
         }
      } else if (m instanceof PathRequest) {

         /* record identity of previous node */
         prevNode = ((PathRequest)m).prevNode;

         /* get the queue for existing or new connection to prev node */
         outCQ = commMgr.getOutboundQueue(prevNode);

         /* send init to that prev node */
         try {
            sendC(new PlanPathInitMessage(pathID, localhost));

            // handle pending messages
            while (!pendingFromS.isEmpty()) {
               handleMessage(pendingFromS.dequeue());
            }
         } catch (PathClosed e) {}

      } else if (m instanceof PlanPathInitMessage) {
         System.out.println("Got connected");

         /* record the identity of the next node */
         nextNode = ((PlanPathInitMessage) m).nextNode;

         /* record the approriate queue */
         outSQ = commMgr.getOutboundQueue(nextNode);

         // handle pending messages
         while (!pendingFromC.isEmpty()) {
            handleMessage(pendingFromC.dequeue());
         }
      } else if (m instanceof PlanningInfo) {
         if (isPlannerNode) {
            if (plan == null) {
               plan = new PlanDistro(pathID);
            }
            plan.addNode(((PlanningInfo) m).node);
         } else {
            try {
               sendS(m);
            } catch (PathClosed e) {
               pendingFromC.enqueue(m);
            }
         }
      } else if (m instanceof PlanningDone) {
         try {
            if (isPlannerNode) {
System.out.println("Planner sending plan");
               sendC(plan);
               plan = null;

               // TODO: create and/or hook up data handler
            } else {
               sendS(new PlanningInfo(pathID, localhost));
               sendS(m);
            }
         } catch (PathClosed e) {
            pendingFromC.enqueue(m);
         }
      } else if (m instanceof PlanDistro) {
System.out.println("Got plan");
         if (! isRootNode) {
            try {
               sendC(m);
            } catch (PathClosed e) {
               pendingFromS.enqueue(m);
            }
         }

         // TODO: create and/or hook up data handler
      }
   }
}
