package FMG.Conductor.dataflow;

import java.util.Vector;

import FMG.Conductor.util.Direction;
import FMG.Conductor.dataflow.messages.*;

public class Cache extends StreamElem {
   Vector cache = new Vector();

   public boolean isBoundary() {
      return true;
   }

   public boolean isEvent() {
      return false;
   }

   public Direction flowDir() {
      return Direction.up;
   }

   protected void cacheData(DataFragment df) {
      df.retain();
      cache.addElement(df);
//      System.out.println("Caching: " + df.segmentID());
   }

   protected void handleAck(int ackedID) {
      while (true) {
         if (cache.isEmpty()) {
            return;
         }

         DataFragment df = (DataFragment) cache.firstElement();

         if (df.segmentID() <= ackedID) {
//            System.out.println("Removing: " + df.segmentID());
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
            cacheData((DataFragment) se);
         }
      } else { /* dir is down */
         if (se instanceof SegmentAck) {
            handleAck(((SegmentAck) se).segmentID);
         }
// Handle retransmission requests here (but return early!)
      }
      swap(dir);
      return se.proceed();
   }
}
