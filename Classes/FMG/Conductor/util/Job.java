package FMG.Conductor.util;

public abstract class Job implements Runnable {
   private Thread thread;

   public abstract void run();

   void setThread(Thread newThread) {
      thread = newThread;
   }

   public Thread getThread() {
      return thread;
   }
}
