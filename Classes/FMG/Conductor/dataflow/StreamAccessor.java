package FMG.Conductor.dataflow;

import FMG.Conductor.util.Direction;
import FMG.Conductor.dataflow.messages.*;

public class StreamAccessor {

   /* WARNING: it is important that we not ask the boundary to do anything
      for us, or we could get lock inversion! */

   protected UpstreamBoundary upstreamBoundary;
   protected DownstreamBoundary downstreamBoundary;
   protected boolean upNeedsService = false;
   protected boolean downNeedsService = false;
   protected boolean upstreamClosed = false;
   protected boolean downstreamClosed = false;

   private Object sync = new Object();

   protected StreamAccessor(UpstreamBoundary upstreamBoundary, 
                  DownstreamBoundary downstreamBoundary) {
      if (upstreamBoundary != null) {
         setUpstreamBoundary(upstreamBoundary);
      }

      if (downstreamBoundary != null) {
         setDownstreamBoundary(downstreamBoundary);
      }
   }

   public void setUpstreamBoundary(UpstreamBoundary newBound) {
      upstreamBoundary = newBound;
      if (newBound != null) {
         newBound.setAccessor(this);
         needsService(newBound);
      }
   }

   public void setDownstreamBoundary(DownstreamBoundary newBound) {
      downstreamBoundary = newBound;
      if (newBound != null) {
         newBound.setAccessor(this);
         needsService(newBound);
      }
   }

   void needsService(Boundary b) {
      synchronized (sync) {
         if (upstreamBoundary==b) {
            upNeedsService = true;
//            sync.notify();
            sync.notifyAll();
            return;
         }
         if (downstreamBoundary==b) {
            downNeedsService = true;
//            sync.notify();
            sync.notifyAll();
            return;
         }
         throw new RuntimeException("Unexpected event");
      }
   }

   void serviceComplete(Boundary b) {
      synchronized (sync) {
         if (upstreamBoundary==b) {
            upNeedsService = false;
//            sync.notify();
            sync.notifyAll();
            return;
         }
         if (downstreamBoundary==b) {
            downNeedsService = false;
//            sync.notify();
            sync.notifyAll();
            return;
         }
         throw new RuntimeException("Unexpected event");
      }
   }

   protected void waitForServiceRequest() {
      synchronized (sync) {
         while (true) {
            if (upNeedsService || downNeedsService) {
               return;
            }

            if (upstreamClosed && downstreamClosed) {
               return;
            }

            try {
               sync.wait();
            } catch (InterruptedException e) {}
         }
      }
   }

   protected void close(Direction dir) {
      synchronized (sync) {
         if (dir.isUp()) {
            upstreamClosed = true;
         } else {
            downstreamClosed = true;
         }

         sync.notifyAll();
      }
   }

   /* return value is true if the event still exists on return */
   public boolean handleEventEntry(DataFragment se) {
      return true;
   }

   public boolean handleEventEntry(EOF eof) {
      return true;
   }

   public boolean handleEventEntry(Shutdown sd) {
      return true;
   }

   public boolean handleEventEntry(InterfaceControl se) {
      return true;
   }

   public boolean handleEventEntry(SegmentAck se) {
      return true;
   }

   public boolean handleEventEntry(SwitchPlan se) {
      setUpstreamBoundary((UpstreamBoundary) se.next(Direction.down));
      return true;
   }

   /* return value is true if we must ensure exit is not closed */
   public boolean handleEventExit(DataFragment se) {
      return true;
   }

   public boolean handleEventExit(EOF eof) {
      return false;
   }

   public boolean handleEventExit(Shutdown sd) {
      return false;
   }

   public boolean handleEventExit(InterfaceControl se) {
      return true;
   }

   public boolean handleEventExit(SegmentAck se) {
      return true;
   }

   public boolean handleEventExit(SwitchPlan se) {
      return true;
   }
}
