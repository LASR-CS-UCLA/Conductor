package FMG.Conductor.planning;

import java.net.InetAddress;
import java.net.Socket;
import java.util.Hashtable;
import java.io.IOException;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.comm.*;

public class PlanCommMgr {

   protected Hashtable outQueues = new Hashtable();
   protected PathFinder pathFinder = new PathFinder();

   public PlanCommMgr() {
      PlanCommServer.createAndStart(this);
      PathAcceptor.createAndStart();
   }

   protected MessageSync connectTo(NodeID node) {
      MessageSync mq = new MessageSync();
      outQueues.put(node, mq);
System.out.println("Creating PlanCommOut for " + node);
      PlanCommOut.createAndStart(mq, node.getAddress());
      return mq;
   }

   public void acceptIncoming(Socket s) {
      MessageSync mq = new MessageSync();
      /* TODO: what do we do if this address is already in the list? */
      outQueues.put(new NodeID(s.getInetAddress()), mq);
      PlanCommOut.createAndStart(mq, s);
System.out.println("Got a new connection from " + s.getInetAddress());
   }

   MessageSync getOutboundQueue(NodeID addr) {
      MessageSync mq = (MessageSync) outQueues.get(addr);

      if (mq == null) {
         mq = connectTo(addr);
      }

      return mq;
   }

   public void seekPath(ConnID connID, NodeID source, 
                        NodeID targetAddr, int targetPort) {
      try {
         pathFinder.sendPathRequest(connID, source, targetAddr, targetPort);
      } catch (IOException e) {
         throw new RuntimeException("Exception sending path request: " + e);
      }
   }
}
