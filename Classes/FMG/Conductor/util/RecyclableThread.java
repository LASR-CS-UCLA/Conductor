package FMG.Conductor.util;

/**
 * The RecyclableThread class is used internally by the ThreadRecycler
 * to dispatch and execute jobs.  Once created and started, this thread
 * is always running.  In-between jobs, it is waiting.  When a job arrives,
 * the job's <code>run()</code> method is executed until it returns.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $
 *
 * @see FMG.Conductor.util.ThreadRecycler
 * @see FMG.Conductor.util.Job
 */

class RecyclableThread extends Thread {
   /**
    * The job that is currently executing.
    */
   protected Runnable job;

   /**
    * Should we stop waiting for jobs?
    */
   protected boolean stopThread = false;

   /**
    * Synchronizer for notifying the thread when new work is ready.
    */
   private Object sync = new Object();

   /**
    * Create a new recyclable thread.  This should normally only be called 
    * by the thread recycler.
    */
   RecyclableThread() {
      super("RecyclableThread(unassigned)");
   }

   /**
    * This method causes a waiting thread to start executing the given new job.
    * @param newJob The job to execute.
    * @return No return value.
    */
   void startJob(Runnable newJob) {
      if (job != null) {
         throw new RuntimeException("Tried to start a new job before " + 
                                    "completion of prior job");
      }
      synchronized (sync) {
         job = newJob;
         if (job instanceof Job) {
            ((Job) job).setThread(this);
         }
         sync.notify();
      }
   }

   /**
    * Stop this thread from waiting for jobs.  If a job is currently running,
    * stop after it's done.
    * @return No return value.
    */
   void stopThread() {
      synchronized (sync) {
         stopThread = true;
         sync.notify();
      }
   }

   /**
    * Do the actual work cycle here.  Wait for a job.  Run the job.  Wait for
    * the next job.
    * @return No return value.
    */
   public void run() {
      while (true) {
         synchronized (sync) {
            // wait for a new job
            while (job == null) {
               if (stopThread) {
                  return;
               }

               try {
                  sync.wait();
               } catch (InterruptedException e) {}
            }
         }

         // run new job
         job.run();

         if (stopThread) {
            return;
         }

         // We're done, clear job and recycle self
         if (Debug.on && (Debug.level > Debug.DEBUG_AID)) {
            setName("RecyclableThread(unassigned)");
         }
         if (job instanceof Job) {
            ((Job) job).setThread(null);
         }
         job = null;
         ThreadRecycler.recycle(this);
      }
   }
}
