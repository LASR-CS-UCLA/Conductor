package FMG.ConductorExt.adaptors.tools;

import java.util.*;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

public class PriorityWriter {

   protected static final int WRITE_GRANULARITY = 1024;
   protected static final String SYNC_KEY = "CommonWriteSync";

   protected AdaptorWindow window;
   protected int priority;
   protected int bytesToWrite;
   protected int bytesWritten;
   protected PrioritySync sync;
   protected int winSize;

   protected long lowerPriStartDelay = 0;

   protected static class PrioritySync {
      protected Hashlist inactiveList = new Hashlist();
      protected Vector waitList = new Vector();
      protected PriorityWriter currentJob = null;
      protected Object schedLock = new Object();

      protected long delayUntilTime = 0;
      protected int delayPriority;
      protected PriorityWriter lastJob;

      void createWriteJob(PriorityWriter writer) {
         inactiveList.addElement(writer);
      }

      void removeWriteJob(PriorityWriter writer) {
         inactiveList.removeElement(writer);
      }

      void requestWrite(PriorityWriter myJob) throws AsyncEventException {
         inactiveList.removeElement(myJob);
         waitList.addElement(myJob);

         schedule();

         while (true) {

            performDelayWait(myJob);

            if (currentJob == myJob) {
               AsyncEventException thrown = null;
               boolean res = false;

               try {
                  res = myJob.doAWriteCycle();
               } catch (AsyncEventException e) {
                  thrown = e;
               }

               if ((res == false) || (thrown != null)) {

                  synchronized (schedLock) {
                     inactiveList.addElement(myJob);
                     waitList.removeElement(myJob);
                     if (currentJob == myJob) {   // if i'm still current
                        currentJob = null;
                     }

                     schedule();
                  }

                  if (thrown != null) {
                     throw thrown;
                  }

                  return;
               }
            } else {
               synchronized (schedLock) {
                  while (currentJob != myJob) {
                     if (Debug.on) {
                        Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                                      this + " waiting for " + myJob);
                     }
                     try {
                        schedLock.wait();
                     } catch (InterruptedException e) {}  // ignore, for now
                  }
                  if (Debug.on) {
                     Debug.println(Debug.ADAPTOR, Debug.DETAIL,
                                   this + " is running");
                  }
               }
            }
         }
      }

      protected final void performDelayWait(PriorityWriter myJob) {
         if (myJob.priority < delayPriority) {
            while (delayUntilTime != 0) {
               long sleepTime = delayUntilTime - System.currentTimeMillis();

               if (sleepTime < 0) {           // has delay time expired?
                  delayUntilTime = 0;
                  return;
               }
               if (Debug.on) {
                  Debug.println(Debug.ADAPTOR, Debug.DETAIL,
                                "Waiting delay time " + sleepTime);
               }
               try {
                  Thread.currentThread().sleep(sleepTime);
               } catch (InterruptedException e) {}
            }
         }
      }

      protected void schedule() {
         PriorityWriter newJob = null;

         synchronized (schedLock) {
            for (int i=waitList.size() - 1; i>=0; i--) {
               PriorityWriter other = (PriorityWriter) waitList.elementAt(i);
               if ((newJob == null) || (newJob.priority < other.priority)) {
                  newJob = other;
               }
            }

            if (newJob != currentJob) {       // has a new job been scheduled?

               /*
                * If the most recent last job is of higher priority and 
                * requires a delay beyond the current one, establish that as
                * the new delay.
                */
               if ((lastJob != null) && (lastJob.priority >= delayPriority) && 
                   (lastJob.lowerPriStartDelay != 0)) {
                  long newDelayTime = System.currentTimeMillis() + 
                                           lastJob.lowerPriStartDelay;
                  if (newDelayTime > delayUntilTime) {
                     delayUntilTime = newDelayTime;
                     delayPriority = lastJob.priority;
                  }
               }
               lastJob = newJob;

               currentJob = newJob;
               if (Debug.on) {
                  Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                                "New current job is " + currentJob);
               }

               schedLock.notifyAll();
            }
         }
      }

   }

   public PriorityWriter(AdaptorWindow window, int priority, IAC iac) {
      this(window, priority, 0, iac);
   }

   public PriorityWriter(AdaptorWindow window, int priority, 
                         long lowerPriStartDelay, IAC iac) {
      this.window = window;
      this.priority = priority;
      this.lowerPriStartDelay = lowerPriStartDelay;

      sync = getSync(iac);

// TODO: need a finalizer to remove a job when it's done
      sync.createWriteJob(this);
   }

   // perhaps not an appropriate use of finalize
   public void finalize() {
      sync.removeWriteJob(this);
   }

   public void setPriority(int priority) {
      this.priority = priority;
   }

   protected PrioritySync getSync(IAC iac) {
      PrioritySync prioritySync = (PrioritySync) iac.lookup(SYNC_KEY);
      if (prioritySync == null) {
         PrioritySync newSync = new PrioritySync();
         iac.store(SYNC_KEY, newSync, false);

         // Note, it may be that (prioritySync != newSync), but that's ok
         prioritySync = (PrioritySync) iac.lookup(SYNC_KEY);
      }

      return prioritySync;
   }

   public void writeData(int len) throws AsyncEventException {
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO,
                       this + " writing " + len + " bytes");
      }
      bytesToWrite = len;
      bytesWritten = 0;

      winSize = window.size();

      while (bytesToWrite > bytesWritten) {
         sync.requestWrite(this);
         if (bytesToWrite > bytesWritten) {
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO,
                             this + " waiting for more data");
            }
            // wait for more data
            winSize += window.expand();
         }
      }
   }

   // how many bytes were written? ... useful in case of exception
   public int bytesWritten() {
      return bytesWritten;
   }

   protected boolean doAWriteCycle() throws AsyncEventException {

      // don't write past end of content length
      if (winSize > (bytesToWrite - bytesWritten)) {
         winSize = bytesToWrite - bytesWritten;
      }

      if (winSize > WRITE_GRANULARITY) {

         window.contract(WRITE_GRANULARITY);
         bytesWritten += WRITE_GRANULARITY;
         winSize -= WRITE_GRANULARITY;

         return true;

      } else { 
   
         // get more data if some is ready
         if (window.dataAvailable()) {
            winSize += window.expand();
            return doAWriteCycle();
         }

         window.contract(winSize);
         bytesWritten += winSize;
         winSize = 0;

         return false;
      }
   }

}
