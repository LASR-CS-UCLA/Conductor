package FMG.Conductor.planning;

import java.util.Vector;

import FMG.Conductor.planning.messages.PlanningMessage;

public class MessageQueue {
   Vector messages = new Vector();

   public synchronized void enqueue(PlanningMessage m) {
      messages.addElement(m);
   }

   public synchronized PlanningMessage dequeue() {
      if (messages.isEmpty()) {
         return null;
      }

      PlanningMessage m = (PlanningMessage) messages.firstElement();
      messages.removeElementAt(0);
      return m;
   }

   public synchronized boolean isEmpty() {
      return messages.isEmpty();
   }
}
