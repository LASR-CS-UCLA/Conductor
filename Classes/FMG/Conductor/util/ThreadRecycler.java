package FMG.Conductor.util;

import java.util.Vector;

public class ThreadRecycler {
   protected static Vector ready = new Vector();

   private ThreadRecycler() {
   }

   public static void startNewJob(Runnable job) {
      startNewJob(job, Thread.NORM_PRIORITY);
   }

   public static synchronized void startNewJob(Runnable job, int priority) {
      RecyclableThread rthread;

      if (ready.isEmpty()) {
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
