package FMG.Conductor.dataflow;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.ConnID;
import FMG.Conductor.dataflow.messages.*;

public class AdaptorWindow extends StreamAccessor {

/* head was downstream, tail was upstream */

   protected ConnID connID;

// TODO: replace with upstreamClosed and downstreamClosed

   String adaptorName;

   public AdaptorWindow(String adaptor, ConnID connID, 
                        UpstreamBoundary upstreamBoundary, 
                        DownstreamBoundary downstreamBoundary) {

      super(upstreamBoundary, downstreamBoundary);
      this.connID = connID;

      /* create and start adaptor */
      adaptorName = adaptor;
      Adaptor.createNewAdaptor(adaptor, this);
   }

   public IAC getStreamIAC() {
      return IAC.getStreamIAC(connID);
   }

   public IAC getNodeIAC() {
      return IAC.getNodeIAC();
   }

   protected void checkForUpwardEvent() throws AsyncEventException {

      for (StreamElem se = downstreamBoundary.getAnEvent();
           (se != null);
           se = downstreamBoundary.getAnEvent()) {

         if (se.handleEntry(this)) {
            throw new AsyncEventException();
         }
      }
   }

   public boolean handleEventEntry(SwitchPlan sp) {
      // TODO: handle deletions
      sp.installAdaptors(adaptorName);
      setUpstreamBoundary((UpstreamBoundary) sp.next(Direction.up));
      sp.checkOffNextAdaptor();
      return true;
   }

   public boolean handleEventEntry(SegmentAck ack) {
      ack.removeSelf();
      upstreamBoundary.putOneOut(ack);
      return false;
   }

   public boolean handleEventEntry(EOF eof) {
      if (eof.flowDir().isUp()) {
         close(Direction.down);
      } else {
         close(Direction.up);
      }

      eof.removeSelf();
      eof.recycle();
      return true;   /* still need to throw an exception */
   }

   public boolean handleEventEntry(Shutdown sd) {
      sd.removeSelf();
      if (sd.flowDir().isUp()) {
         upstreamBoundary.putOneOut(sd);
      } else {
         downstreamBoundary.putOneOut(sd);
      }
      return true;
   }

   protected void checkForDownwardEvent() throws AsyncEventException {
      StreamElem se = upstreamBoundary.getAnEvent();

      if (se != null) {

         if (se.handleEntry(this)) {
            throw new AsyncEventException();
         }
      }
   }

   /* waits for a byte and then moves until it would block */
   public int expand() throws AsyncEventException {
      return expand(1);
   }

   /* moves at least bytesDesired bytes */
   public int expand(int bytesDesired) throws AsyncEventException {
      int bytesAdded = 0;

      while (true) {
         if (downNeedsService) {
            checkForUpwardEvent();
         }

         if (upNeedsService) {
            /* bytes available? */
            bytesAdded += upstreamBoundary.movePastBytes();
         }

         /* are we done? */
         if (bytesAdded >= bytesDesired) {
            return bytesAdded;
         }

         if (upNeedsService) {
            checkForDownwardEvent();
         }

         waitForServiceRequest();
      }
   }

   // Move until the given byte is found
   public int expand(byte targetByte) throws AsyncEventException {
      int bytesAdded = 0;
      StreamElem seen;

      seen = upstreamBoundary.next(Direction.down);

      while (true) {
         if (downNeedsService) {
            checkForUpwardEvent();
         }

         if (upNeedsService) {
            /* bytes available? */
            bytesAdded += upstreamBoundary.movePastBytes();
         }

         /* Look at newly encorporated bytes.  Are we done? */
         while (seen.next(Direction.up)!=upstreamBoundary) {
            seen = seen.next(Direction.up);
            if (seen.containsByte(targetByte)) {
               return bytesAdded;
            }
         }

         if (upNeedsService) {
            checkForDownwardEvent();
         }

         waitForServiceRequest();
      }
   }

   public void advanceSwitchPlan() {
      if (downstreamBoundary.next(Direction.up) instanceof SwitchPlan) {
         downstreamBoundary.swapEventOut();
      } else {
         throw new RuntimeException("attempted advanceSwitchPlan on " + 
                                    downstreamBoundary.next(Direction.up));
      }
   }

   public void contract() {
      contract(upstreamBoundary);
   }

   public void contract(Pointer p) {
      downstreamBoundary.moveToPointer(p);
   }

   public void contract(int n) {
      downstreamBoundary.advance(n);
   }

   public void insertPointer(Pointer p) {
      downstreamBoundary.insertPointer(p);
   }

   public int getPosition(Pointer p) {
      return p.distanceTo(downstreamBoundary, Direction.down);
   }

   public int countRemaining(Pointer p) {
      return p.distanceTo(upstreamBoundary, Direction.up);
   }

   public int size() {
      return upstreamBoundary.distanceTo(downstreamBoundary, Direction.down);
   }

   public boolean inputClosed() {
      return upstreamClosed;
   }

   public boolean outputClosed() {
      return downstreamClosed;
   }

   public boolean switchPlanInWindow() {
      for (StreamElem se = downstreamBoundary; 
           se != upstreamBoundary; 
           se = se.next(Direction.up)) {
         if (se instanceof SwitchPlan) {
            return true;
         }
      }

      return false;
   }

   public void closeInput() {
      /* create EOF and push it up */
      close(Direction.up);
      EOF eof = EOF.getNewMessage(Direction.up);

      upstreamBoundary.insert(eof, Direction.down);
      upstreamBoundary.swapEventOut();
   }

   public void closeOutput() {
      /* create an EOF and contract it out */
      EOF eof = EOF.getNewMessage(Direction.neutral);

      downstreamBoundary.insert(eof, Direction.up);
      eof.handleExit(this);
      downstreamBoundary.swapEventOut();
   }

   /* called only after an adaptor returns */
   void removeSelf() {
      /* empty the window */
      if (downstreamClosed) {
         if (! upstreamClosed) {
            closeInput();
         }
         /* input and output are closed, destroy everything */
         for (StreamElem se = upstreamBoundary.next(Direction.down);
              !se.isBoundary();
              se = upstreamBoundary.next(Direction.down)) {
            se.removeSelf();
            se.recycle();
         }
      } else {
         contract();
      }

if (upstreamBoundary.safeNext(Direction.down) != downstreamBoundary) {
   throw new RuntimeException("Window.removeSelf(): didn't make window empty");
}

      /* now merge away the boundaries */
      upstreamBoundary.merge(downstreamBoundary);
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();

      sb.append("AdaptorWindow[");
      sb.append(adaptorName);
      sb.append("]");
      if (Debug.level > Debug.DATA_DETAIL) {
         sb.append("{");
         for (StreamElem se = downstreamBoundary; 
              (se != upstreamBoundary); 
              se = se.next(Direction.up)) {
            sb.append(se.toString());
            sb.append(", ");
         }
         sb.append(upstreamBoundary.toString());
         sb.append("}");
      }
      return sb.toString();
   }
}
