package FMG.Conductor.util;

import java.util.Hashtable;
import java.util.Enumeration;

/**
 * The timer class allows an event to be delivered to an object implementing
 * the Timeable interface at some time in the future.
 * <p>
 * TODO: This is a horible implementation!!!  A hashtable is the wrong
 *       choice for data structure because only one event can be schedule
 *       at a given millisecond.  Some sort of sorted vector would be better.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $
 *
 * @see FMG.Conductor.util.Timeable
 */

public class Timer extends Thread {

   /**
    * The list of scheduled times and associated Timeable objects to notify.
    */
   Hashtable timeableList = new Hashtable();

   /**
    * Create a new timer.  Since the timing functionality is implemented as 
    * a separate thread, each timer should be created and started from a 
    * static method (so this constructor is not public).
    * @see FMG.Conductor.util.Timer#createTimer
    */
   protected Timer() {
      super();
      if (Debug.on && (Debug.level > Debug.DEBUG_AID)) {
         setName("Timer");
      }
   }

   /**
    * Creates and starts a new timer thread.
    * @return A new Timer object ready for scheduling events.
    */
   public static Timer createTimer() {
      Timer timer = new Timer();
      timer.setPriority(MIN_PRIORITY);
      timer.start();
      return timer;
   }

   /**
    * Obtain the time of the first scheduled event.
    * @return The time of the first schedule event, in milliseconds.
    */
   protected synchronized long getFirstTime() {
      Enumeration times = timeableList.keys();
      long min = Long.MAX_VALUE;

      while (times.hasMoreElements()) {
         long t = ((Long) times.nextElement()).longValue();
         if (t<min) {
            min = t;
         }
      }

      return min;
   }

   /**
    * Waits until the given time (in milliseconds).  We expect, however,
    * to be interrupted if a new event is scheduled.
    * @return No return value.
    * @exception java.lang.InterruptedException if we need to wake up before
    *                                           the current timeout (e.g., a 
    *                                           new event has been scheduled)
    */
   protected void waitUntil(long time) throws InterruptedException {
      long waitTime = time - System.currentTimeMillis();
      if (waitTime > 0) {
         sleep(waitTime);
      }
   }

   /**
    * Handle a particular event from our timeable list.  Tell the Timeable 
    * object associated with a particular event that the time is up and 
    * remove this event from the list.
    * @param time The timestamp of the event in question.
    * @return No return value.
    */
   protected synchronized void signalTimeUp(long time) {
      Timeable timeable = (Timeable) timeableList.remove(new Long(time));
      if (timeable != null) {
         timeable.timeExpired();
      }
   }

   /**
    * This method implements the main event handling loop.  In each iteration,
    * the time of the first scheduled event is determined, the thread sleeps
    * until that time, and then the registered object is notified.  If the
    * sleep call is interrupted (which will happen if a new event is 
    * scheduled) the sleep is cancelled, and the loop is restarted.
    * @return No return value.
    */
   public void run() {
      while (true) {
         try {
            long first = getFirstTime();
            waitUntil(first);
            signalTimeUp(first);
         } catch (InterruptedException e) { }
      }
   }

   /**
    * This is the main scheduling mechanism for clients.  This method will 
    * schedule the given Timeable object to be notified after the given 
    * amount of time.  Once the time has expired, the 
    * <code>timeExpired()</code> method of the given Timeable object will 
    * be called.
    * @see FMG.Conductor.util.Timeable
    * @see FMG.Conductor.util.Timeable#timeExpired
    * @param millis The amount of time (in milliseconds) to wait before 
    *               delivering the event.  Normally this is a timeout of 
    *               some sort.
    * @param object The object to notify once the specified time has expired.
    * @return No return value
    */
   public synchronized void signalAfter(long millis, Timeable object) {
      Long target = new Long(System.currentTimeMillis() + millis);
      timeableList.put(target, object);
      this.interrupt();
   }
}
