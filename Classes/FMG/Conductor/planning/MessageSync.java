package FMG.Conductor.planning;

import java.util.Vector;

import FMG.Conductor.planning.messages.PlanningMessage;

public class MessageSync {
   MessageQueue messages = new MessageQueue();
   boolean closed = false;

   public synchronized void putMessage(PlanningMessage m) throws PathClosed {
      if (closed) {
         throw new PathClosed("Cannot enqueue on closed path");
      }

System.out.println("Queueing message of class " + m.getClass());

      messages.enqueue(m);
      notifyAll();
   }

   public synchronized PlanningMessage getMessage() 
                                    throws InterruptedException {
      while (messages.isEmpty()) {
         wait();
      }

      PlanningMessage m = messages.dequeue();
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
