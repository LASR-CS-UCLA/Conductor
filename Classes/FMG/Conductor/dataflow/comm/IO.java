package FMG.Conductor.dataflow.comm;

import java.net.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.messages.*;

public abstract class IO extends StreamAccessor {

   protected InputJob reader = new InputJob(this);
   protected OutputJob writer = new OutputJob(this);

   private Object socketLock = new Object();
   protected boolean socketSet = false;
   protected Socket s;

   private int lastSegmentID = 0;

   Direction dir;

   protected IOManager manager;

   private Direction queueDir;
   private StreamElem toBeOutput;

   public IO(UpstreamBoundary upstreamBoundary, Direction dir, 
             IOManager manager) {
      super(upstreamBoundary, (DownstreamBoundary) null);
      this.dir = dir;
      this.manager = manager;
   }

   protected void startThreads() {
      ThreadRecycler.startNewJob(reader);
      ThreadRecycler.startNewJob(writer);
   }

   public void setSocket(Socket s) {
      synchronized (socketLock) {
         this.s = s;
         createStreams();
         socketSet = true;
         socketLock.notifyAll();
      }
   }  

   protected abstract void createStreams();

   protected void waitForSocket() {
      synchronized (socketLock) {
         while (socketSet == false) {
            try {
               socketLock.wait();
            } catch (InterruptedException e) {}
         }
      }
   }

   public boolean isConnected() {
      return socketSet;
   }

   public Message getAMessage() {
      while (true) {
         StreamElem ret = null;

         if (upNeedsService) {
            ret = upstreamBoundary.getOne();
         }

         if ((ret == null) && (downNeedsService)) {
            ret = downstreamBoundary.getAnEvent();
         }

         if ((ret != null) && (ret.handleEntry(this))) {
            ret.removeSelf();
            return (Message) ret;
         }

         if (upstreamClosed && downstreamClosed) {
            return null;
         }

         if ((!upNeedsService) && (!downNeedsService)) {
            prepareToBlock();
            waitForServiceRequest();
         }
      }
   }

   public void putAMessage(Message m) {
      StreamElem newElem = (StreamElem) m;

      if (newElem.flowDir().isUp()) {

         if (newElem.handleExit(this) && 
             ((upstreamBoundary == null) || (upstreamClosed))) {
// TODO: figure out what to do here
//              newElem.recycle();
//System.out.println("WARNING: Tried to send " + m + " along closed path!!");
//              return;
            throw new RuntimeException("Case not handled");
         }

         upstreamBoundary.putOneOut(newElem);

      } else {  /* not an upward moving stream element */
         if (newElem.handleExit(this) && 
             ((downstreamClosed) || (downstreamBoundary == null))) {
            throw new RuntimeException("Case not handled");
         }

         downstreamBoundary.putOneOut(newElem);
      }
   }

   public boolean handleEventEntry(SwitchPlan sp) {
      sp.installAdaptors();
      setUpstreamBoundary((UpstreamBoundary) sp.next(Direction.up));
      return true;
   }

   public boolean handleEventExit(DataFragment df) {
      df.informOfPreviousSegmentID(lastSegmentID);
      lastSegmentID = df.segmentID();
      return true;
   }

   public boolean handleEventExit(SwitchPlan sp) {
      manager.makeInputIO(this);
      return true;
   }

   public abstract void handleInputStream();
   public abstract void handleOutputStream();
   public abstract void prepareToBlock();

}
