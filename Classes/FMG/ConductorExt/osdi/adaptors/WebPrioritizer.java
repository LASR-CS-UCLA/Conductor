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

import FMG.Conductor.util.Debug;
import FMG.Conductor.dataflow.*;

public class WebPrioritizer extends Adaptor implements PriorityWriter {

   /// used by getHeaderLine
   private byte[] buf = new byte[200];

   protected static int WRITE_GRANULARITY = 1024;

   protected static String SYNC_KEY = "WebPrioritizer.SYNC";

   protected PriorityWriteSync prioritySync;

   protected int contentLen;

   protected int contentBytesWritten;

   public WebPrioritizer(AdaptorWindow window, String parameter) {
      super(window, parameter);

      IAC iac = getNodeIAC();
      prioritySync = (PriorityWriteSync) iac.lookup(SYNC_KEY);
      if (prioritySync == null) {
         PriorityWriteSync newSync = new PriorityWriteSync();
         iac.store(SYNC_KEY, newSync, false);

         // Note, it may be that (prioritySync != newSync), but that's ok
         prioritySync = (PriorityWriteSync) iac.lookup(SYNC_KEY);
      }

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "New WebPrioritizer instantiated");
      }
   }

   private String getHeaderLine(DataAccessPointer p) 
                                                throws AsyncEventException {
      // look for a newline in the window
      int len = p.distanceTo((byte) '\n');

      // if a newline is not in the window, wait for one
      while (len == -1) {
         window.expand((byte) '\n');
         len = p.distanceTo((byte) '\n');
      }

      // ensure enough buffer space
      if (buf.length < len) {
         buf = new byte[len];
      }

      p.getBytes(buf, 0, 0, len);     // copy data
      p.advance(len+1);               // advance past newline

      if (buf[len-1] == '\r') {
         len--;
      }

      return new String(buf, 0, len);
   }

   public void handleFlow() {
      DataAccessPointer p = new DataAccessPointer();

      try {
         try {
            while (true) {
               window.insertPointer(p);

               // TODO: is this a good default?
               contentLen = -1;

               // process the header
               while (true) {
                  String header = getHeaderLine(p);
//System.out.println("Header: " + header);
   
                  if (header.length() == 0) {
                     break;
                  }
   
                  if (header.startsWith("Content-Length:")) {
//System.out.println("Getting content length");
                     contentLen=Integer.parseInt(header.substring(16));
                  }
               }

               // don't count the header in bytes written
               contentBytesWritten = -1 * window.getPosition(p);
               p.removeSelf();

//System.out.println("job length is " + contentLen);

               prioritySync.createWriteJob(this, contentLen);
               try {
                  prioritySync.requestWrite(this);
               } catch (ExceptionWhileWriting e) {
                  throw (AsyncEventException) e.thrown;
               }
   
//System.out.println("Done with header, working on data with a length of " 
//                       + contentLen);
   
               // process the data
               while (contentBytesWritten < contentLen) {
                  window.expand();
                  try {
                     prioritySync.requestWrite(this);
                  } catch (ExceptionWhileWriting e) {
                     throw (AsyncEventException) e.thrown;
                  }
               }
//System.out.println("job is done");
            }
         } catch (AsyncEventException e) {
            try {
               if (window.inputClosed() || window.outputClosed()) {
//System.out.println("EOF reached");
                  p.removeSelf();
                  if (window.size() > 0) {
                     prioritySync.requestWrite(this);
                  }
                  prioritySync.removeWriteJob(this);
                  window.closeOutput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  prioritySync.requestWrite(this);
                  window.advanceSwitchPlan();
               }
            } catch (ExceptionWhileWriting x) {
               throw new RuntimeException("this shouldn't happen");
            }
         }
      } catch (InterruptedException e) {
         throw new RuntimeException("Case not handled");
      }
   }

   private final int max(int a, int b) {
      return (a > b ? a : b);
   }

   public boolean doAWriteCycle() throws AsyncEventException {
      int winSize = window.size();
//System.out.println(this + " doing a write");

      // don't write past end of content length
      if (winSize > (contentLen - contentBytesWritten)) {
         winSize = contentLen - contentBytesWritten;
      }

      if (winSize > WRITE_GRANULARITY) {

         window.contract(WRITE_GRANULARITY);
         contentBytesWritten += WRITE_GRANULARITY;

         return true;

      } else {

         window.contract(winSize);
         contentBytesWritten += winSize;

         if (window.dataAvailable()) {
            window.expand(0);
         }

//System.out.println("Job of priority " + contentLen + " has " + window.size() + " bytes left");
         return (window.size() != 0);

      }
   }
}
