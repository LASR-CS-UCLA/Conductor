package FMG.Conductor.util;

import java.util.Vector;

public class ThreadRecycler {
   protected static Vector ready = new Vector();

   private ThreadRecycler() {
   }

   public static synchronized void startNewJob(Runnable job) {
      RecyclableThread rthread;

      if (ready.isEmpty()) {
         rthread = new RecyclableThread();
         rthread.setPriority(Thread.NORM_PRIORITY);
         rthread.start();
      } else {
         rthread = (RecyclableThread) ready.firstElement();
         ready.removeElementAt(0);
      }

      rthread.startJob(job);
   }

   synchronized static void recycle(RecyclableThread rthread) {
      ready.addElement(rthread);
   }
}
