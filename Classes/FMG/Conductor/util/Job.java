package FMG.Conductor.util;

public abstract class Job implements Runnable {
   protected Thread currentThread;

   public abstract void run();

   void setThread(Thread newThread) {
      currentThread = newThread;
   }

   public Thread getThread() {
      return currentThread;
   }
}
