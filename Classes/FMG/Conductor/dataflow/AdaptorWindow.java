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
         if (se instanceof DataSegment) {
            int len = ((DataSegment) se).length();
            if (pos + len > targetPos) {
               return ((DataSegment) se).getByte(targetPos - pos);
            }
            pos += len;
         }
         se = se.next(Direction.up);
      }
      throw new RuntimeException("getByte(): accessed data outside of window");
   }

   public void replaceByte(int targetPos, byte b) {
      StreamElem se = head.next(Direction.up);
      int pos = 0;

      while (se != tail) {
         if (se instanceof DataSegment) {
            int len = ((DataSegment) se).length();
            if (pos + len > targetPos) {
               ((DataSegment) se).setByte(targetPos - pos, b);
               return;
            }
            pos += len;
         }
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

      while (se != tail) {
         if (se instanceof DataSegment) {
            DataSegment ds = (DataSegment) se;
            int segLen = ds.length();

            if (segLen > start) {  /* found start? */
               /* get available bytes */
               int count = min(len - bytesCopied, segLen);
               ds.getBytes(bytes, targetPos, start, count);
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
      DataSegment first = null;  /* segment starting with first byte of data 
                                    to replace */
      DataSegment last = null;   /* segment starting after last byte of data 
                                    to replace */

      /* find first segment */
      for (se = head.next(Direction.up); (se != tail); 
                                              se = se.next(Direction.up)) {
         if (se instanceof DataSegment) {
            DataSegment ds = (DataSegment) se;
            int segLen = ds.length();

            if (segLen < targetStart) {
               /* not there yet */
               targetStart -= segLen;
            } else {
               if (targetStart != 0) {
                  /* split the segment if we didn't fall at the start of one */
                  first = ds.getTail(segLen - targetStart - 1);
                  ds.truncate(targetStart + 1);
                  ds.insert(first, Direction.up);
               } else {
                  first = ds;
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
         if (se instanceof DataSegment) {
            DataSegment ds = (DataSegment) se;
            int segLen = ds.length();

            if (segLen < targetLen) {
               /* not there yet */
               targetLen -= segLen;
            } else {
               if (targetLen != 0) {
                  /* split the segment if we didn't fall at the start of one */
                  last = ds.getTail(segLen - targetLen);
                  ds.truncate(targetLen);
                  ds.insert(last, Direction.up);
               } else {
                  last = ds;
               }
               break;
            }
         }
      }

      if (last == null) {
         throw new RuntimeException("This shouldn't happen");
      }

      /* TODO: do segment combination here */

      /* remove everything between first and last */
      se = first;
      while (se != last) {
         StreamElem nextElem = se.next(Direction.up);
         se.removeSelf();
         se = nextElem;
      }
      /* Note: variable first is no longer valid here */

      /* TODO: use appropriate segment id */

      /* insert the new data */
      while (sourceLen > 0) {
         DataSegment newSegment = DataSegment.getNewMessage(bytes, 
                                                       sourceStart, sourceLen);
         sourceLen -= newSegment.length();
         sourceStart += newSegment.length();
         last.insert(newSegment, Direction.down);
      }
   }

/* TODO: add IAC operations */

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
