package FMG.Conductor.planning;

import java.util.Vector;

import FMG.Conductor.planning.messages.PlanningMessage;

public class MessageQueue {
   Vector messages = new Vector();
   boolean closed = false;

   public synchronized void enqueue(PlanningMessage m) throws PathClosed {
      if (closed) {
         throw new PathClosed("Cannot enqueue on closed path");
      }

      messages.addElement(m);
      notifyAll();
   }

   public synchronized PlanningMessage dequeue() throws InterruptedException {
      while (messages.isEmpty()) {
         wait();
      }

      PlanningMessage m = (PlanningMessage) messages.firstElement();
      messages.removeElementAt(0);
      return m;
   }

   public synchronized boolean empty() {
      return messages.isEmpty();
   }

   public synchronized void close() {
      closed = true;
   }
}
