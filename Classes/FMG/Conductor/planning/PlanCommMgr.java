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
      PlanCommOut.createAndStart(mq, node.getAddress());
      return mq;
   }

   public void acceptIncoming(Socket s) {
      MessageSync mq = new MessageSync();
      /* TODO: what do we do if this address is already in the list? */
      outQueues.put(new NodeID(s.getInetAddress()), mq);
      PlanCommOut.createAndStart(mq, s);
   }

   MessageSync getOutboundQueue(NodeID addr) {
      MessageSync mq = (MessageSync) outQueues.get(addr);

      if (mq == null) {
         mq = connectTo(addr);
      }

      return mq;
   }

   public void seekPath(ConnID connID, NodeID sourceAddr, int sourcePort,
                        NodeID targetAddr, int targetPort) {
      try {
         pathFinder.sendPathRequest(connID, sourceAddr, sourcePort, 
                                            targetAddr, targetPort);
      } catch (IOException e) {
         throw new RuntimeException("Exception sending path request: " + e);
      }
   }
}
