package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

public class SegmentAck extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(SegmentAck.class);

   public int segmentID;

   public static SegmentAck getNewMessage(int segmentID) {
      SegmentAck m = (SegmentAck) recycler.getOne();
      m.segmentID = segmentID;
      return m;
   }

   public static SegmentAck getNewMessage(DataInputStream is) 
                                                      throws IOException {
      SegmentAck m = (SegmentAck) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      segmentID = is.readInt();
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      os.writeInt(segmentID);
   }

   public Direction flowDir() {
      return Direction.up;
   }

   public boolean isBoundary() {
      return false;
   }

   public void proceed() {
      StreamElem se = next(Direction.up);
      while (! se.isBoundary()) {
        if (se instanceof SegmentAck) {
           se.removeSelf();
           se.recycle();
        } else {
           swap(Direction.up);
        }
        se = next(Direction.up);
      }
   }

   public int distanceTo(byte b) {
      throw new RuntimeException("This shouldn't happen");
   }

   public String toString() {
      return "SegmentAck(" + segmentID + ")";
   }
}
