package FMG.Conductor.util;

import java.util.Hashtable;
import java.util.Enumeration;

public class Timer extends Thread {

   Hashtable timeableList = new Hashtable();

   Timer() {
      super();
      if (Debug.level > Debug.DEBUG_AID) {
         setName("Timer");
      }
   }

   public static Timer createTimer() {
      Timer timer = new Timer();
      timer.setPriority(MIN_PRIORITY);
      timer.start();
      return timer;
   }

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

   protected void waitUntil(long time) throws InterruptedException {
      long waitTime = time - System.currentTimeMillis();
      if (waitTime > 0) {
         sleep(waitTime);
      }
   }

   protected synchronized void signalTimeUp(long time) {
      Timeable timeable = (Timeable) timeableList.remove(new Long(time));
      if (timeable != null) {
         timeable.timeExpired();
      }
   }

   public void run() {
      while (true) {
         try {
            long first = getFirstTime();
            waitUntil(first);
            signalTimeUp(first);
         } catch (InterruptedException e) { }
      }
   }

   public synchronized void signalAfter(long millis, Timeable object) {
      Long target = new Long(System.currentTimeMillis() + millis);
      timeableList.put(target, object);
      this.interrupt();
   }
}
