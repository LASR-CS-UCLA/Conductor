package FMG.Conductor.dataflow;

import java.util.Vector;

import FMG.Conductor.util.Debug;
import FMG.Conductor.util.Direction;
import FMG.Conductor.dataflow.messages.*;

public class Cache extends Boundary {
   Vector cache = new Vector();

   public boolean isBoundary() {
      return true;
   }

   public Direction flowDir() {
      return Direction.up;
   }

   protected void cacheData(DataFragment df) {
      df = df.duplicate();
      cache.addElement(df);
   }

   protected void handleAck(int ackedID) {
      while (true) {
         if (cache.isEmpty()) {
            return;
         }

         DataFragment df = (DataFragment) cache.firstElement();

         if (df.segmentID() <= ackedID) {
            df.recycle();
            cache.removeElementAt(0);
         } else {
            return;
         }
      }
   }

   public int handleNewAdjacent(Direction dir, StreamElem se) {
      if (dir.isUp()) {
         if (se instanceof DataFragment) {
            DataFragment df = (DataFragment) se;
            cacheData(df);
            recordSegmentation(df);
         }

      } else { /* dir is down */

         // handle ack
         if (se instanceof SegmentAck) {
            handleAck(((SegmentAck) se).segmentID);

         // handle retransmission request
         } else if (se instanceof RetransRequest) {
            // pull out retrans request and recycle it (save segment id)
            int lastReceivedSegmentID = 
                        ((RetransRequest) se).lastReceivedSegmentID();
            se.unlink();
            se.recycle();

            // forward 
            return retransmitData(lastReceivedSegmentID);
         }
      }

      if (se.isBoundary()) {
         return 0;
      }

      swap(dir);
      return se.proceed() + next(dir).proceed();
   }

   protected int retransmitData(int lastReceivedSegmentID) {
      int adjustment = 0;

      if (Debug.on) {
         Debug.println(Debug.DATAFLOW, Debug.INFO, 
                       this + ": Retransmission starting after segment " + 
                       lastReceivedSegmentID);
      }

      RetransStart rs = RetransStart.getNewMessage(lastReceivedSegmentID);
      if (Debug.on) {
         Debug.println(Debug.RELIABILITY, Debug.INFO, 
                       this + " sending " + rs);
      }
      insert(rs, Direction.down);
      adjustment += rs.proceed();

      int index = 0;
      DataFragment df = null;

      while (index < cache.size()) {
         df = (DataFragment) cache.elementAt(index);
         if (df.segmentID() > lastReceivedSegmentID) {
            break;
         }
         index++;
      }

      // no data needed to be retransmitted
      if (index == cache.size()) {
         return adjustment;
      }

      df = df.duplicate();   // duplicate for retransmission
      if (!df.isBlock() && 
          (df.segmentID() - df.length() < lastReceivedSegmentID)) {
         // split of the unnecessary part of the segment and throw it away
         DataFragment tail = df.split(df.length() - df.segmentID() + 
                                      lastReceivedSegmentID);
         df.unlink();
         df.recycle();
         df = tail;
      }

      if (Debug.on) {
         Debug.println(Debug.DATAFLOW, Debug.DETAIL,
                       this + ": Retransmitting " + df);
      }
      insert(df, Direction.down);
      adjustment++;

      while (++index < cache.size()) {
         df = ((DataFragment) cache.elementAt(index)).duplicate();
         if (Debug.on) {
            Debug.println(Debug.DATAFLOW, Debug.DETAIL,
                          this + ": Retransmitting " + df);
         }
         insert(df, Direction.down);
         adjustment++;
      }

      if (Debug.on) {
         Debug.println(Debug.DATAFLOW, Debug.INFO, 
                       this + ": Retransmitted " + adjustment + 
                              " DataFragment objects");
      }

      return adjustment;
   }
}
