package FMG.Conductor.util;

class RecyclableThread extends Thread {
   Runnable job;

   synchronized void startJob(Runnable newJob) {
      if (job != null) {
         throw new RuntimeException("Tried to start a new job before " + 
                                    "completion of prior job");
      }
      job = newJob;
      if (job instanceof Job) {
         ((Job) job).setThread(this);
      }
      notify();
   }

   public synchronized void run() {
      while (true) {
         // wait for a new job
         while (job == null) {
            try {
               wait();
            } catch (InterruptedException e) {}
         }

         // run new job
         job.run();

         // We're done, clear job and recycle self
         if (job instanceof Job) {
            ((Job) job).setThread(null);
         }
         job = null;
         ThreadRecycler.recycle(this);
      }
   }
}
