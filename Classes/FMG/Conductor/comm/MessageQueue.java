package FMG.Conductor.comm;

import java.util.Vector;

/**
 * The MessageQueue is a container class used for storing Message objects
 * in FIFO order.  This class is safe for use between threads but provides
 * no blocking or signalling.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class MessageQueue {
   /** The underlying storage for the data */
   Vector messages = new Vector();

   /**
    * Add a message to the tail of the queue.
    * @param m The new message.
    * @return No return value.
    */
   public synchronized void enqueue(Message m) {
      messages.addElement(m);
   }

   /**
    * Pull a message off the head of the queue.
    * @return The oldest message in the queue, or null if the queue is empty.
    */
   public synchronized Message dequeue() {
      if (messages.isEmpty()) {
         return null;
      }

      Message m = (Message) messages.firstElement();
      messages.removeElementAt(0);
      return m;
   }

   /**
    * Determine if the queue is empty.
    * @return True iff the queue is empty.
    */
   public synchronized boolean isEmpty() {
      return messages.isEmpty();
   }
}
