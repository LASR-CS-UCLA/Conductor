import java.util.Vector;

public final class JobQueue {
   Vector everRequested = new Vector();

   Object tbdLock = new Object();
   Vector highPriQueue = new Vector();
   Vector lowPriQueue = new Vector();

   Object inProgressLock = new Object();
   Vector inProgress = new Vector();

   public void enqueueJob(String newJob) {
      enqueueJob(newJob, false);
   }

   public void enqueueJob(String newJob, boolean isHighPriority) {
      if (newJob == null) {
         return;
      }

      newJob = newJob.intern();

      synchronized (tbdLock) {
         if (everRequested.contains(newJob)) {
            return;
         } else {
            everRequested.addElement(newJob);
         }

         (isHighPriority ? highPriQueue : lowPriQueue).addElement(newJob);
         tbdLock.notify();
      }
   }

   public String getJob() {
      synchronized (tbdLock) {
         try {
            while (true) {
               if (highPriQueue.size() > 0) {
                  String result = (String) highPriQueue.firstElement();
                  highPriQueue.removeElementAt(0);
                  inProgress.addElement(result);
                  return result;
               } else if (lowPriQueue.size() > 0) {
                  String result = (String) lowPriQueue.firstElement();
                  lowPriQueue.removeElementAt(0);
                  inProgress.addElement(result);
                  return result;
               } else {
                  tbdLock.wait();
               }
            }
         } catch (InterruptedException e) {
            return null;
         }
      }
   }

   public void jobComplete (String job) {
      synchronized (inProgressLock) {
         inProgress.removeElement(job);
         inProgressLock.notifyAll();
      }
   }

   public void waitForWorkCompletion() {
      synchronized (inProgressLock) {
         while ((inProgress.size() != 0) || (lowPriQueue.size() != 0) || 
                (highPriQueue.size() != 0)) {
            try {
               inProgressLock.wait();
            } catch (InterruptedException e) { }
         }
      }
   }
}
