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
 * @version $Revision: 1.5 $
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
