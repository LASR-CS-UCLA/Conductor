/*
 * Copyright (c) 2001 The Regents of the University of California.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 * 3. All advertising materials mentioning features or use of this software
 *    must display the following acknowledgement:
 *      This product includes software developed by the University of
 *      California, Los Angeles and its contributors.
 * 4. Neither the name of the University nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE REGENTS AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE REGENTS OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 */

package FMG.ConductorExt.osdi.adaptors;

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
