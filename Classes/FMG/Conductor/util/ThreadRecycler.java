package FMG.Conductor.util;

import java.util.Vector;

public class ThreadRecycler {
   protected static Vector ready = new Vector();

   private static int count = 0;
   private static int tens = 0;

   private ThreadRecycler() {
   }

   public static void startNewJob(Runnable job) {
      startNewJob(job, Thread.NORM_PRIORITY);
   }

   public static synchronized void startNewJob(Runnable job, int priority) {
      RecyclableThread rthread;

      if (ready.isEmpty()) {
         if (++count > 9) {
            count = 0;
            tens++;
            if (Debug.level > Debug.RECYCLING) {
               Debug.println("ThreadRecycler created " + tens + "0 threads");
            }
         }
         rthread = new RecyclableThread();
         rthread.start();
      } else {
         rthread = (RecyclableThread) ready.firstElement();
         ready.removeElementAt(0);
      }

      rthread.setPriority(priority);

      rthread.startJob(job);
   }

   synchronized static void recycle(RecyclableThread rthread) {
      ready.addElement(rthread);
   }
}
