package FMG.Conductor.extensions.osdi.adaptors;

import FMG.Conductor.util.Debug;
import FMG.Conductor.dataflow.*;

public class WebPrioritizer extends Adaptor implements PriorityWriter {

   /// used by getHeaderLine
   private byte[] buf = new byte[200];

   protected static int WRITE_GRANULARITY = 10240;

   protected static String SYNC_KEY = "WebPrioritizer.SYNC";

   protected PriorityWriteSync prioritySync;

   public WebPrioritizer(AdaptorWindow window) {
      super(window);

      IAC iac = getNodeIAC();
      prioritySync = (PriorityWriteSync) iac.lookup(SYNC_KEY);
      if (prioritySync == null) {
         PriorityWriteSync newSync = new PriorityWriteSync();
         iac.store(SYNC_KEY, newSync, false);

         // Note, it may be that (prioritySync != newSync), but that's ok
         prioritySync = (PriorityWriteSync) iac.lookup(SYNC_KEY);
      }

      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New WebPrioritizer instantiated");
      }
   }

   private String getHeaderLine(DataAccessPointer p) 
                                                throws AsyncEventException {
      // look for a newline in the window
      int len = p.distanceTo((byte) '\n');

      // if a newline is not in the window, wait for one
      if (len == -1) {
         window.expand('\n');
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
      int jobLen = 0;   // TODO: is this the right default?

      DataAccessPointer p = new DataAccessPointer();
      window.insertPointer(p);

      try {
         try {
            // process the header
            while (true) {
               String header = getHeaderLine(p);
//   System.out.println("Header: " + header);
   
               if (header.length() == 0) {
                  break;
               }
   
               if (header.startsWith("Content-Length:")) {
                  jobLen=Integer.parseInt(header.substring(16));
               }
            }
            p.removeSelf();
   
            prioritySync.createWriteJob(this, jobLen);
            try {
               prioritySync.requestWrite(this);
            } catch (ExceptionWhileWriting e) {
               throw (AsyncEventException) e.thrown;
            }
   
//   System.out.println("Done with header, working on data with a length of " 
//                       + jobLen);
   
            // process the data
            while (true) {
               window.expand();
               try {
                  prioritySync.requestWrite(this);
               } catch (ExceptionWhileWriting e) {
                  throw (AsyncEventException) e.thrown;
               }
            }
         } catch (AsyncEventException e) {
            try {
               if (window.inputClosed() || window.outputClosed()) {
                  prioritySync.requestWrite(this);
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
System.out.println(this + " doing a write");
//System.out.println("Window size is " + winSize);
      if (winSize > WRITE_GRANULARITY) {
//System.out.println("contracting " + WRITE_GRANULARITY + " bytes");
         window.contract(WRITE_GRANULARITY);
         return true;
      } else {
         if (window.dataAvailable()) {
            window.expand();
            return doAWriteCycle();
         }
//System.out.println("contracting " + winSize + " bytes");
         window.contract(winSize);
         return false;
      }
   }
}
