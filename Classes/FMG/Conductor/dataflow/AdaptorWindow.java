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
   }

   /* assmues locks are already held */
   protected void checkForDownwardEvent() throws AsyncEventException {
      StreamElem se = tail.next(Direction.up);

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

   // Move until the given character is found
   public int expand(char targetChar) throws AsyncEventException, 
                                             InterruptedException {
      int bytesAdded = 0;
      StreamElem seen;
      byte targetByte = (byte) targetChar;

      lockMonitor.lockAll();

      seen = tail.next(Direction.down);

      try {
         while (true) {
            checkForUpwardEvent();

            /* bytes available? */
            bytesAdded += tail.moveToNextEvent();

            /* Look at newly encorporated bytes.  Are we done? */
            while (seen.next(Direction.up)!=tail) {
               if (seen.containsByte(targetByte)) {
                  return bytesAdded;
               }
               seen = seen.next(Direction.up);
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
System.out.println(this.toString());
         throw new RuntimeException("attampted advanceSwitchPlan on " + 
                                    head.next(Direction.up));
      }
   }

   public void contract() throws InterruptedException {
      contract(size());
   }

   public void contract(int n) throws InterruptedException {
      downstreamLock.lock();

      head.moveByBytes(n);

      downstreamLock.notifyMonitors();
      downstreamLock.unlock();
   }

   public byte getByte(int targetPos) {
      StreamElem se = head.next(Direction.up);
      int pos = 0;

      while (se != tail) {
         if (se instanceof DataFragment) {
            int len = se.length();
            if (pos + len > targetPos) {
               return ((DataFragment) se).getByte(targetPos - pos);
            }
            pos += len;
         }
         se = se.next(Direction.up);
      }
      throw new RuntimeException("getByte(): accessed data outside of window");
   }

   // TODO: is this the right way to do this?
   public int getInteger(int targetPos) {
      return 0;
   }

   public void replaceByte(int targetPos, byte b) {
      StreamElem se = head.next(Direction.up);
      int pos = 0;

      while (se != tail) {
         int len = se.length();
         if (pos + len > targetPos) {
            ((DataFragment) se).setByte(targetPos - pos, b);
            return;
         }
         pos += len;
         se = se.next(Direction.up);
      }
      throw new RuntimeException("getByte(): accessed data outside of window");
   }

   private int min(int i, int j) {
      return (i<j ? i : j);
   }

   public void getBytes(byte[] bytes, int targetPos, int start, int len) {
      StreamElem se = head.next(Direction.up);
      int bytesCopied = 0;

      if (len <= 0) {
         if (len == 0) {
            return;
         }
         throw new RuntimeException("Bad argumenet.");
      }

      while (se != tail) {
         if (se instanceof DataFragment) {
            DataFragment df = (DataFragment) se;
            int segLen = df.length();

            if (segLen > start) {  /* found start? */
               /* get available bytes */
               int count = min(len - bytesCopied, segLen);
               df.getBytes(bytes, targetPos, start, count);
               bytesCopied += count;
               targetPos += count;
               start = 0;   /* subsequent copies start from first byte */

               if (bytesCopied >= len) {
                  if (bytesCopied > len) {
                     throw new RuntimeException("this shouldn't happen");
                  }
                  return;
               }

            } else {   /* still looking for start */
               start -= segLen;
            }
         }
         se = se.next(Direction.up);
      }
      throw new RuntimeException("getByte(): accessed data outside of window");
   }

   /* targetStart is relative to head */
   public void replaceBytes(byte[] bytes, int sourceStart, int sourceLen, 
                            int targetStart, int targetLen) {
      StreamElem se;
      DataFragment first = null;  /* segment starting with first byte of data 
                                    to replace */
      StreamElem last = null;   /* segment starting after last byte of data 
                                    to replace */

      if ((sourceLen == 0) && (targetLen == 0)) {
         return;
      }

      if ((sourceLen < 0) && (targetLen < 0)) {
         throw new RuntimeException("Bad argument");
      }

      /* find first segment */
      for (se = head.next(Direction.up); (se != tail); 
                                              se = se.next(Direction.up)) {
         if (se instanceof DataFragment) {
            DataFragment df = (DataFragment) se;
            int segLen = df.length();

            if (segLen < targetStart) {
               /* not there yet */
               targetStart -= segLen;
            } else {
               if (targetStart != 0) {
                  /* split the segment if we didn't fall at the start of one */
                  first = df.split(targetStart + 1);
               } else {
                  first = df;
               }
               break;
            }
         }
      }

      if (first == null) {
         throw new RuntimeException("This shouldn't happen");
      }

      /* find last segment */
      for (se = first; (se != tail); se = se.next(Direction.up)) {
         if (se instanceof DataFragment) {
            DataFragment df = (DataFragment) se;
            int segLen = df.length();

            if (segLen <= targetLen) {
               /* not there yet */
               targetLen -= segLen;
            } else {
               if (targetLen != 0) {
                  /* split the segment if we didn't fall at the start of one */
                  last = df.split(targetLen);
               } else {
                  last = df;
               }
               break;
            }
         }
      }

      if (last == null) {
         last = tail;
      }

      /* TODO: do segment combination here */
      /* TODO: deal with non-data segments */

      /* remove everything between first and last */
      se = first;
      while (se != last) {
         StreamElem nextElem = se.next(Direction.up);
         se.removeSelf();
         se.recycle();
         se = nextElem;
      }
      /* Note: variable first is no longer valid here */

      /* TODO: use appropriate segment id */

      /* insert the new data */
      while (sourceLen > 0) {
         DataFragment newFragment = DataFragment.getNewMessage(bytes, 
                                                       sourceStart, sourceLen);
         sourceLen -= newFragment.length();
         sourceStart += newFragment.length();
         last.insert(newFragment, Direction.down);
      }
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
