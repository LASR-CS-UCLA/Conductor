package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

public class SegmentAck extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(SegmentAck.class);

   public int segmentID;

   private static int messageID = -1;

   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return SegmentAck.getNewMessage(is);
   }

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
//System.out.println("SegmentAck received at " + System.currentTimeMillis());
      segmentID = is.readInt();
   }

   public void writeToRaw(OutputStream os) throws IOException {
      throw new RuntimeException("This souldn't happen!!!");
   }

   public void sendSelf(DataOutputStream os) throws IOException {
//System.out.println("SegmentAck sending at " + System.currentTimeMillis());
      os.writeInt(segmentID);
   }

   public Direction flowDir() {
      return Direction.up;
   }

   public boolean isBoundary() {
      return false;
   }

   public boolean isEvent() {
      return true;
   }

   public int proceed() {
      StreamElem se = next(Direction.up);
      while (! se.isBoundary()) {
        if (se instanceof SegmentAck) {
           se.removeSelf();
           se.recycle();
//System.out.println("Did ack combination");
        } else {
           swap(Direction.up);
        }
        se = next(Direction.up);
      }
      return se.handleNewAdjacent(Direction.down, this);
   }

   public int handleNewAdjacent(Direction dir, StreamElem se) {
      if (dir.isUp()) {
         return proceed();
      } else {
         return 0;
      }
   }

   public boolean handleEntry(StreamAccessor sa) {
//System.out.println("SegmentAck Entering " + sa + " at " + System.currentTimeMillis());
      return sa.handleEventEntry(this);
   }

   public boolean handleExit(StreamAccessor sa) {
//System.out.println("SegmentAck Exiting " + sa + " at " + System.currentTimeMillis());
      return sa.handleEventExit(this);
   }

   public int distanceTo(byte b) {
      throw new RuntimeException("This shouldn't happen");
   }

   public String toString() {
      return "SegmentAck(" + segmentID + ")";
   }
}
