package FMG.Conductor.util;

class RecyclableThread extends Thread {
   Runnable job;

   synchronized void startJob(Runnable newJob) {
      if (job != null) {
         throw new RuntimeException("Tried to start a new job before " + 
                                    "completion of prior job");
      }
System.out.println("RecyclableThread: Assigning new work(" + newJob + ")");
      job = newJob;
      notify();
   }

   public synchronized void run() {
      while (true) {
System.out.println("RecyclableThread: waiting for work");
         // wait for a new job
         while (job == null) {
            try {
               wait();
            } catch (InterruptedException e) {}
         }
System.out.println("RecyclableThread: working");

         // run new job
         job.run();

System.out.println("RecyclableThread: done");
         // We're done, clear job and recycle self
         job = null;
         ThreadRecycler.recycle(this);
      }
   }
}
