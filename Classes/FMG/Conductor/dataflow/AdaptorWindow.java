package FMG.Conductor.dataflow;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.dataflow.adaptors.*;

public class AdaptorWindow {

   protected WindowBoundary head = new WindowBoundary();  /* downstream */
   protected WindowBoundary tail = new WindowBoundary();  /* upstream */

   protected Lock downstreamLock;
   protected Lock upstreamLock;
   protected LockMonitor lockMonitor = new LockMonitor();

   protected boolean inputClosed = false;
   protected boolean outputClosed = false;

   public AdaptorWindow(String adaptor, Lock upstreamLock, 
                        Lock downstreamLock, StreamElem where) {
      this.upstreamLock = upstreamLock;
      this.downstreamLock = downstreamLock;

      /* NOTE: order is important here */
      lockMonitor.setLock(upstreamLock, 0);
      lockMonitor.setLock(downstreamLock, 1);

      /* put the boundaries into the linked list */
      where.insert(tail,Direction.up);
      where.insert(head,Direction.up);

      /* create and start adaptor */
      Adaptor.createNewAdaptor(adaptor, this);
   }

   /* waits for a byte and then moves until it would block */
   public int expand() throws AsyncEventException, InterruptedException {
      return expand(1);
   }

   /* moves at least bytesDesired bytes */
   public int expand(int bytesDesired) throws AsyncEventException, 
                                              InterruptedException {
      StreamElem se;
      int bytesAdded = 0;

      lockMonitor.lockAll();

      try {
         while (true) {
            /* upward moving event? */
            se = head.next(Direction.down);
            if ((!se.isBoundary()) && se.flowDir().isUp()) {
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

               throw new AsyncEventException();
            }  /* upward event */

            /* bytes available? */
            bytesAdded += tail.moveToNextEvent();

            /* are we done? */
            if (bytesAdded >= bytesDesired) {
               return bytesAdded;
            }

            /* downward or stationary event is next? */
            se = tail.next(Direction.up);
            if ((! se.isBoundary()) && (! se.flowDir().isUp())) {

               if (se instanceof SwitchPlan) {
                  throw new RuntimeException("Case not handled");
               }

               se.swap(Direction.down);

               /* deal with any local consequences here */
               if (se instanceof EOF) {
                  inputClosed = true;
               }

               se.proceed();
               if ((head.next(Direction.up) == se) && (se.flowDir().isDown())) {
                  head.swap(Direction.up);
                  head.next(Direction.down).proceed();
                  downstreamLock.notifyMonitors();
               }
               throw new AsyncEventException();
            }

            /* wait for more events or data */
            lockMonitor.waitAll();
         }
      } finally {
         /* no matter how we leave, we must unlock all locks */
         lockMonitor.unlockAll();
      }
   }

   public void contract(int n) throws InterruptedException {
      downstreamLock.lock();

      head.moveByBytes(n);

      downstreamLock.notifyMonitors();
      downstreamLock.unlock();
   }

   public int size() {
      return tail.distanceTo(head, Direction.down);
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
}
