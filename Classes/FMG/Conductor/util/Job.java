package FMG.Conductor.util;

/** 
 * The Job class is mean to be used in conjunction with the ThreadRecycler
 * class to lower the startup cost for transient units of execution.  The 
 * Job class is the preferred runnable unit for use with the ThreadRecycler.
 * A subclass of Job should perform its work by overriding the 
 * <code>run()</code> method.  Use the ThreadRecycler's 
 * <code>startnewJob()</code> method to execute an instantiated Job object.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.4 $
 *
 * @see FMG.Conductor.util.ThreadRecycler
 * @see FMG.Conductor.util.ThreadRecycler#startNewJob
 */

public abstract class Job implements Runnable {
   /**
    * A handle for the Thread object actually running our Job.
    */
   protected Thread currentThread;

   /**
    * Subclass this method to do the actual work for this job.  When this
    * method returns, the thread will get recycled for use by future jobs.
    * @return No return vale.
    */
   public abstract void run();

   /**
    * Initializes <code>currentThread</code>.
    * @return No return vale.
    */
   void setThread(Thread newThread) {
      currentThread = newThread;
   }

   /**
    * Provides access outside of the Job to our current thread.
    * @return A handle to the thread currently executing the job.
    */
   public Thread getThread() {
      return currentThread;
   }
}
