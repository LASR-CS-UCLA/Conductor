package FMG.Conductor.comm;

import java.util.Vector;

/**
 * The MessageSync is a container class and synchronization primitive.
 * It provides a FIFO message queue.  In addition, if the queue is empty,
 * a call to <code>getMessage()</code> will block until another thread calls
 * <code>putMessage()</code>.
 * <p>
 * This class also has a notion of being <i>open</i> or <i>closed</i>.  
 * Initially, the object is <i>open</i>, and messages can be added or removed.
 * Once <code>close()</code> is called, no further messages can be added.
 * Also, a call to <code>getMessage()</code> on a closed and empty MessageSync
 * will cause an exception, notifying the caller of the closure.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 */

public class MessageSync {

   /** The underlying data storage. */
   MessageQueue messages = new MessageQueue();

   /** Are we in the closed state? */
   boolean closed = false;

   /**
    * Add a message to the end of the queue.  If a thread is blocked waiting 
    * for a message, it will be notified.
    * @param m The message to add.
    * @return No return value.
    * @exception FMG.Conductor.comm.MessageFlowClosed if close() has been 
    *                                                 called.
    */
   public synchronized void putMessage(Message m) throws MessageFlowClosed {
      if (closed) {
         throw new MessageFlowClosed("Cannot enqueue on closed queue");
      }

      messages.enqueue(m);
      notifyAll();
   }

   /**
    * Get a message from the front of the queue.  The thread will block if
    * the queue is empty.
    * @return The oldest message in the queue.
    * @exception FMG.Conductor.comm.MessageFlowClosed if close() has been 
    *                                                 called and the queue is 
    *                                                 empty.
    * @exception java.lang.InterruptedException if the thread had blocked,
    *                                           but was later interrupted.
    */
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

   /**
    * Is the queue empty?
    * @return True iff the queue is empty.
    */
   public synchronized boolean isEmpty() {
      return messages.isEmpty();
   }

   /**
    * Put the queue in the closed state.  Further calls to 
    * <code>putMessage()</code> will throw an exception.  Calls to 
    * <code>getMessage()</code> will throw an exception if the queue is empty.
    * @return No return value.
    */
   public synchronized void close() {
      closed = true;
      notifyAll();
   }
}
