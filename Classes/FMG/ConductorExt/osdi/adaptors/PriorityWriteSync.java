package FMG.Conductor.extensions.osdi.adaptors;

import java.util.*;

public class PriorityWriteSync {

   Hashtable inactiveList = new Hashtable();
   Vector waitList = new Vector();
   PriorityJob currentJob = null;
//   Object runLock = new Object();
   Object schedLock = new Object();

   private class PriorityJob {
       long len;
       PriorityWriter writer;

       private PriorityJob(PriorityWriter writer, long len) {
          this.len = len;
          this.writer = writer;
       }
   }

   public void createWriteJob(PriorityWriter writer, long jobLen) {
      inactiveList.put(writer, new PriorityJob(writer, jobLen));
   }

   public void removeWriteJob(PriorityWriter writer) {
      inactiveList.remove(writer);
   }

   public void requestWrite(PriorityWriter writer) 
                        throws InterruptedException, ExceptionWhileWriting {
      PriorityJob myJob = (PriorityJob) inactiveList.remove(writer);

      if (myJob == null) {
         throw new RuntimeException("Call to requestWrite() before call to " +
                                    "createWriteJob()");
      }

      waitList.addElement(myJob);
      schedule();

      while (true) {
         if (currentJob == myJob) {
            Exception thrown = null;
            boolean res = false;

            try {
               res = writer.doAWriteCycle();
            } catch (Exception e) {
               thrown = e;
            }

            if ((res == false) || (thrown != null)) {
               
               synchronized (schedLock) {
                  inactiveList.put(writer, myJob);
                  waitList.removeElement(myJob);
                  if (currentJob == myJob) {   // if i'm still current
                     currentJob = null;
                  }

                  schedule();
               }

               if (thrown != null) {
                  throw new ExceptionWhileWriting(thrown);
               }

               return;
            }
         } else {
            synchronized (schedLock) {
               while (currentJob != myJob) {
//System.out.println("waiting for " + myJob);
                  schedLock.wait();
//System.out.println(myJob + " is running");
               }
            }
         }
      }
   }

   protected void schedule() {
      PriorityJob newJob = null;

      synchronized (schedLock) {
         for (int i=waitList.size() - 1; i>=0; i--) {
            PriorityJob other = (PriorityJob) waitList.elementAt(i);
            if ((newJob == null) || (newJob.len > other.len)) {
               newJob = other;
            }
         }

         if (newJob != currentJob) {
            currentJob = newJob;
//System.out.println("New current job is " + currentJob);
            schedLock.notifyAll();
         }
      }
   }
}
