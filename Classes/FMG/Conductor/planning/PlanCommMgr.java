package FMG.Conductor.planning;

import java.net.InetAddress;
import java.net.Socket;
import java.util.Hashtable;

import FMG.Conductor.planning.comm.*;

public class PlanCommMgr {

   protected Hashtable outQueues = new Hashtable();

   public PlanCommMgr() {
      (new PlanCommServer(this)).start();
      (new PathAcceptor()).start();
   }

   protected MessageQueue connectTo(InetAddress addr) {
      MessageQueue mq = new MessageQueue();
      outQueues.put(addr, mq);
      (new PlanCommOut(mq, addr)).start();
      return mq;
   }

   public void acceptIncoming(Socket s) {
      MessageQueue mq = new MessageQueue();
      /* TODO: what do we do if this address is already in the list? */
      outQueues.put(s.getInetAddress(), mq);
      (new PlanCommOut(mq, s)).start();
System.out.println("Got a new connection from " + s.getInetAddress());
   }

   MessageQueue getOutboundQueue(InetAddress addr) {
      MessageQueue mq = (MessageQueue) outQueues.get(addr);

      if (mq == null) {
         mq = connectTo(addr);
      }

      return mq;
   }
}
