package FMG.Conductor.comm;

import java.util.Vector;

public class MessageQueue {
   Vector messages = new Vector();

   public synchronized void enqueue(Message m) {
      messages.addElement(m);
   }

   public synchronized Message dequeue() {
      if (messages.isEmpty()) {
         return null;
      }

      Message m = (Message) messages.firstElement();
      messages.removeElementAt(0);
      return m;
   }

   public synchronized boolean isEmpty() {
      return messages.isEmpty();
   }
}
