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
      (new PlanCommServer(this)).start();
      (new PathAcceptor()).start();
   }

   protected MessageSync connectTo(InetAddress addr) {
      MessageSync mq = new MessageSync();
      outQueues.put(addr, mq);
      (new PlanCommOut(mq, addr)).start();
      return mq;
   }

   public void acceptIncoming(Socket s) {
      MessageSync mq = new MessageSync();
      /* TODO: what do we do if this address is already in the list? */
      outQueues.put(s.getInetAddress(), mq);
      (new PlanCommOut(mq, s)).start();
System.out.println("Got a new connection from " + s.getInetAddress());
   }

   MessageSync getOutboundQueue(InetAddress addr) {
      MessageSync mq = (MessageSync) outQueues.get(addr);

      if (mq == null) {
         mq = connectTo(addr);
      }

      return mq;
   }

   public void seekPath(ConnID connID, InetAddress source, 
                        InetAddress targetAddr, int targetPort) {
      try {
         pathFinder.sendPathRequest(connID, source, targetAddr, targetPort);
      } catch (IOException e) {
         throw new RuntimeException("Exception sending path request: " + e);
      }
   }
}
