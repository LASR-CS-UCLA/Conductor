package FMG.Conductor.dataflow;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.ConnID;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.dataflow.adaptors.*;

public class AdaptorWindow {

   protected WindowBoundary head = new WindowBoundary();  /* downstream */
   protected WindowBoundary tail = new WindowBoundary();  /* upstream */

   protected Lock downstreamLock;
   protected Lock upstreamLock;
   protected LockMonitor lockMonitor = new LockMonitor();

   protected ConnID connID;

   protected boolean inputClosed = false;
   protected boolean outputClosed = false;

   String adaptorName;

   public AdaptorWindow(String adaptor, ConnID connID, Lock upstreamLock, 
                        Lock downstreamLock, StreamElem where) {
      this.upstreamLock = upstreamLock;
      this.downstreamLock = downstreamLock;

      /* NOTE: order is important here */
      lockMonitor.setLock(upstreamLock, 0);
      lockMonitor.setLock(downstreamLock, 1);

      /* put the boundaries into the linked list */
      where.insert(tail,Direction.up);
      where.insert(head,Direction.up);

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

   /* assmues locks are already held */
   protected void checkForUpwardEvent() throws AsyncEventException {
      StreamElem se = head.next(Direction.down);

      while ((!se.isBoundary()) && se.flowDir().isUp()) {
         /* move into window */
         head.swap(Direction.down);

         /* deal with any local consequences here */
         if (se instanceof EOF) {
            outputClosed = true;
         }

         /* allow it to proceed */
         head.next(Direction.up).proceed();

         /* did it get to the other side? */
         if (tail.next(Direction.down) == se) {
            if (se instanceof EOF) {
               inputClosed = true;
            }

            tail.swap(Direction.down);
            tail.next(Direction.up).proceed();
            upstreamLock.notifyMonitors();
         }

         if (! (se instanceof SegmentAck)) {
            throw new AsyncEventException();
         }
         se = head.next(Direction.down);
      }  /* upward event */
   }

   /* assmues locks are already held */
   protected void checkForDownwardEvent() throws AsyncEventException {
      StreamElem se = tail.next(Direction.up);

// TODO: Currently this doesn't need to happen because messages flowing
//       in the other direction are supposed to fix this in proceed()
//       Which is better?
//       If we go this route, do we have to deal with multiple upflowing 
//       messages?
//       Look for similar code in IO
//
//      if ((! se.isBoundary()) && (se.flowDir().isUp())) {
//System.out.println("Found upward event at output");
//         se.proceed();
//         upstreamLock.notifyMonitors();
//         se = tail.next(Direction.up);
//      }

      if ((! se.isBoundary()) && (! se.flowDir().isUp())) {

         if (se instanceof SwitchPlan) {
            SwitchPlan sp = (SwitchPlan) se;
            sp.installAdaptors(upstreamLock, adaptorName);
            // TODO: handle deletions
            sp.checkOffNextAdaptor();
         }

         se.swap(Direction.down);

         /* deal with any local consequences here */
         if (se instanceof EOF) {
            inputClosed = true;
         }

         se.proceed();
         if ((head.next(Direction.up) == se) && se.flowDir().isDown()) {
            head.swap(Direction.up);
            head.next(Direction.down).proceed();
            downstreamLock.notifyMonitors();
         }

         throw new AsyncEventException();
      }
   }

   /* waits for a byte and then moves until it would block */
   public int expand() throws AsyncEventException, InterruptedException {
      return expand(1);
   }

   /* moves at least bytesDesired bytes */
   public int expand(int bytesDesired) throws AsyncEventException, 
                                              InterruptedException {
      int bytesAdded = 0;

      lockMonitor.lockAll();

      try {
         while (true) {
            checkForUpwardEvent();

            /* bytes available? */
            bytesAdded += tail.moveToNextEvent();

            /* are we done? */
            if (bytesAdded >= bytesDesired) {
               return bytesAdded;
            }

            checkForDownwardEvent();

            /* wait for more events or data */
            lockMonitor.waitAll();
         }
      } finally {
         /* no matter how we leave, we must unlock all locks */
         lockMonitor.unlockAll();
      }
   }

   // Move until the given byte is found
   public int expand(byte targetByte) throws AsyncEventException, 
                                             InterruptedException {
      int bytesAdded = 0;
      StreamElem seen;

      seen = tail.next(Direction.down);

      lockMonitor.lockAll();

      try {
         while (true) {
            checkForUpwardEvent();

            /* bytes available? */
            bytesAdded += tail.moveToNextEvent();

            /* Look at newly encorporated bytes.  Are we done? */
            while (seen.next(Direction.up)!=tail) {
               seen = seen.next(Direction.up);
               if (seen.containsByte(targetByte)) {
                  return bytesAdded;
               }
            }

            checkForDownwardEvent();

            /* wait for more events or data */
            lockMonitor.waitAll();
         }
      } finally {
         /* no matter how we leave, we must unlock all locks */
         lockMonitor.unlockAll();
      }
   }

   public void advanceSwitchPlan() throws InterruptedException {
      if (head.next(Direction.up) instanceof SwitchPlan) {
         downstreamLock.lock();
         head.swap(Direction.up);
         downstreamLock.notifyMonitors();
         downstreamLock.unlock();
      } else {
         throw new RuntimeException("attempted advanceSwitchPlan on " + 
                                    head.next(Direction.up));
      }
   }

   public void contract() throws InterruptedException {
      contract(size());
   }

   public void contract(Pointer p) throws InterruptedException {
      downstreamLock.lock();

      while (head.next(Direction.up) != p) {
         head.swap(Direction.up);
         head.next(Direction.down).proceed();
      }

      downstreamLock.notifyMonitors();
      downstreamLock.unlock();
   }

   public void contract(int n) throws InterruptedException {
      downstreamLock.lock();

      head.advance(n);

      downstreamLock.notifyMonitors();
      downstreamLock.unlock();
   }

/* Removed data access oriented window functions from here */

   public void insertPointer(Pointer p) {
      head.insertPointer(p);
   }

   public int getPosition(Pointer p) {
      return p.distanceTo(head, Direction.down);
   }

   public int countRemaining(Pointer p) {
      return p.distanceTo(tail, Direction.up);
   }

   public int size() {
      return tail.distanceTo(head, Direction.down);
   }

   public boolean inputClosed() {
      return inputClosed;
   }

   public boolean outputClosed() {
      return outputClosed;
   }

   public boolean switchPlanInWindow() {
      for (StreamElem se = head; se != tail; se = se.next(Direction.up)) {
         if (se instanceof SwitchPlan) {
            return true;
         }
      }

      return false;
   }

   public void closeInput() {
      /* create EOF and push it up */
      inputClosed = true;
      EOF eof = EOF.getNewMessage(Direction.up);

      try {
         upstreamLock.lock();
      } catch (InterruptedException e) {
         throw new RuntimeException("not implemented");
      }

      tail.insert(eof, Direction.up);
      eof.proceed();

      upstreamLock.notifyMonitors();
      upstreamLock.unlock();
   }

   public void closeOutput() {
      StreamElem eof;

      try {
         downstreamLock.lock();
      } catch (InterruptedException e) {
         throw new RuntimeException("not implemented");
      }

      if (inputClosed) {
         eof = tail.next(Direction.down);
         if (! (eof instanceof EOF)) {
            throw new RuntimeException("Expected EOF message");
         }
         eof.removeSelf();
         /* note, this may still leave some data in the window */
      } else {
         /* create an EOF and contract it out */
         eof = EOF.getNewMessage(Direction.neutral);
      }

      head.insert(eof, Direction.down);
      eof.proceed();

      downstreamLock.notifyMonitors();
      downstreamLock.unlock();
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();

      sb.append("AdaptorWindow{");
      for (StreamElem se = head; (se != tail); se = se.next(Direction.up)) {
         sb.append(se.toString());
         sb.append(", ");
      }
      sb.append(tail.toString());
      sb.append("}");
      return sb.toString();
   }
}
