package FMG.Conductor.comm;

import java.util.Vector;

public class MessageSync {
   MessageQueue messages = new MessageQueue();
   boolean closed = false;

   public synchronized void putMessage(Message m) throws MessageFlowClosed {
      if (closed) {
         throw new MessageFlowClosed("Cannot enqueue on closed path");
      }

System.out.println("Queueing message of class " + m.getClass());

      messages.enqueue(m);
      notifyAll();
   }

   public synchronized Message getMessage() throws InterruptedException {
      while (messages.isEmpty()) {
         wait();
      }

      Message m = messages.dequeue();
System.out.println("DeQueueing message of type " + m.getClass());
      return m;
   }

   public synchronized boolean isEmpty() {
      return messages.isEmpty();
   }

   public synchronized void close() {
      closed = true;
   }
}
