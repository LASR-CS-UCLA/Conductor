package FMG.Conductor.comm;

import java.util.Vector;

public class MessageSync {
   MessageQueue messages = new MessageQueue();
   boolean closed = false;

   public synchronized void putMessage(Message m) throws MessageFlowClosed {
      if (closed) {
         throw new MessageFlowClosed("Cannot enqueue on closed queue");
      }

      messages.enqueue(m);
      notifyAll();
   }

   public synchronized Message getMessage() 
                          throws InterruptedException, MessageFlowClosed {
      while (messages.isEmpty()) {
         if (closed) {
            throw new MessageFlowClosed("Cannot dequeue on closed queue");
         }

         wait();
      }

      Message m = messages.dequeue();
      return m;
   }

   public synchronized boolean isEmpty() {
      return messages.isEmpty();
   }

   public synchronized void close() {
      closed = true;
      notifyAll();
   }
}
