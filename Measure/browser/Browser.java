public class Browser {

   static final int NUM_THREADS = 5;

   static JobQueue jobQueue = new JobQueue();

   public static void main(String[] args) {
      for (int i=0; i<NUM_THREADS; i++) {
         (new WorkerThread(jobQueue)).start();
      }

      for (int i=0; i<args.length; i++) {
         jobQueue.enqueueJob(args[i]);
         jobQueue.waitForWorkCompletion();
      }
   }
}
