package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.comm.IO;

public class DataFragment extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(DataFragment.class);

   /* For debugging only */
   private static int tensSent = 0;
   private static int numSent = 0;
   private static int tensReceived = 0;
   private static int numReceived = 0;

   DataBlock data;
// TODO: these really should be short's
   int first; /* position of first byte */
   int last; /* position of last byte */

   /* used for encoding and decoding booleans for transmission */
   private static final byte IS_BLOCKSEG = 0x1;
   private static final byte IS_EOS      = 0x2;

   /*
    * True if this is a real segment.  False if this is a bunch of 
    * unsegmented bytes.
    */
   protected boolean blockSegment;

   /*
    * True if this is the last fragment in the segment.
    */
   protected boolean endOfSegment;

   /* 
    * ID of this segment 
    *      for single segments, this is the id of the last combined segment
    *        (but it's only valid when endOfSegment is true)
    *      for unsegmented bytes, this is the id of the last byte.
    */
   protected int segmentID;

   private static int messageID = -1;

   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }

   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return DataFragment.getNewMessage(is);
   }

   public static DataFragment getNewMessage() throws IOException {
      DataFragment df = (DataFragment) recycler.getOne();
      df.data = DataBlock.getNewMessage();
      df.first = 0;
      df.last = 0;

      df.segmentID = 0;

      return df;
   }

   public static DataFragment getNewMessage(DataInputStream is)
                                                throws IOException {
      DataFragment df = (DataFragment) recycler.getOne();
      df.receiveSelf(is);

      return df;
   }

   public static DataFragment getNewMessage(byte[] bytes, int start, int len) {
      if ((len < 0) || (start < 0)) {
         throw new RuntimeException("This shouldn't happen");
      }

      DataFragment df = (DataFragment) recycler.getOne();
      df.data = DataBlock.getNewMessage();
      df.first = 0;
      len = df.data.storeBytes(bytes, start, len);
      df.last = len - 1;
      df.blockSegment=true;
      df.endOfSegment=false;   // by default

      return df;
   }

   /* 
    *  Split a fragment into two.  This fragment will now consist of
    *  the first "length" bytes.  A new fragment is returned containing
    *  the tail bytes.
    */
   public DataFragment split(int length) {
      if ((length <= 0) || (length >= last - first + 1)) {
         throw new RuntimeException("This shouldn't happen");
      }

      // Create tail fragment
      DataFragment df = (DataFragment) recycler.getOne();
      df.data = data;
      df.data.retain();     /* retain data until fragment is recycled */
      df.first = first + length;
      df.last = last;

      // set reliability attributes of tail
      df.blockSegment = blockSegment;
      df.segmentID = segmentID;
      df.endOfSegment = endOfSegment;

      // Truncate original fragment
      last = first + length - 1;

      // fix reliability attributes of original fragment
      if (blockSegment) {
         endOfSegment = false;
      } else {
         segmentID = segmentID + last - df.last;
      }

      insert(df, Direction.up);

      return df;
   }

   public byte getByte(int pos) {
      return data.data[first + pos];
   }

   public void getBytes(byte[] bytes, int targetPos, int start, int len) {
      if (len > last - first + 1) {
         throw new RuntimeException("this shouldn't happen");
      }
      data.getBytes(bytes, targetPos, start + first, len);
   }

   public void setByte(int pos, byte b) {
      data.data[first + pos] = b;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
//System.out.println("DataFrag received at " + System.currentTimeMillis());
      byte flags = is.readByte();

      /* interpret flags, and decode related data */
      blockSegment = ((flags & IS_BLOCKSEG) > 0);
      endOfSegment = ((flags & IS_EOS) > 0);
      if (blockSegment && endOfSegment) {
         segmentID = is.readInt();
      }

      /* get the data */
      int len = (int) is.readShort();

      if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
         numReceived++;
         if (numReceived == 10) {
            numReceived=0;
            tensReceived++;
            System.out.println("Received " + tensReceived + "0 messages");
         }
      }

      if (len < 0) {
         throw new RuntimeException("This shouldn't happen");
      }
      data = DataBlock.getNewMessage();
      data.readBytes(is, len);
      first = 0;
      last = len - 1;
   }

   public void sendSelf(DataOutputStream os) throws IOException {
//System.out.println("DataFrag sending at " + System.currentTimeMillis());
      byte flags = (byte) ((endOfSegment ? IS_EOS : 0) | 
                           (blockSegment ? IS_BLOCKSEG : 0));

      if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
         numSent++;
         if (numSent == 10) {
            numSent=0;
            tensSent++;
            System.out.println("Sent " + tensSent + "0 messages");
         }
      }

      os.writeByte(flags);

      if (blockSegment && endOfSegment) {
         os.writeInt(segmentID);
      }

      /* send data */
      os.writeShort((short) (last - first + 1));
      data.writeBytes(os, first, last);
   }

   public void readRawBytes(InputStream is) throws IOException {
      first = 0;
      last = data.readBytes(is) - 1;

      blockSegment = false;
      endOfSegment = true;
   }

   public String toString() {
      /* create a string buffer of approximately the right size */
      StringBuffer sb = new StringBuffer(last - first + 20);

// TODO: add segmenting info
      sb.append("DataFragment[");
      sb.append(first);
      sb.append(",");
      sb.append(last);
      sb.append("](");
      if ((Debug.level > Debug.DATA_DETAIL) || (first == last)) {
         sb.append(Debug.printableString(data.data, first, last));
      } else {
         sb.append(Debug.printableChar(data.data[first]));
         sb.append("..");
         sb.append(Debug.printableChar(data.data[last]));
      }
      sb.append(")");

      return sb.toString();
   }

   public int length() {
      return last - first + 1;
   }

   public boolean containsByte(byte targetByte) {
      for (int i = first; i <= last; i++) {
         if (data.data[i] == targetByte) {
            return true;
         }
      }
      return false;
   }

   public int distanceTo(byte targetByte) {
      for (int i = first; i <= last; i++) {
         if (data.data[i] == targetByte) {
            /* found here, return position */
            return (i - first);
         }
      }

      int res = next(Direction.up).distanceTo(targetByte);
      if (res == -1) {
         /* wasn't found further on */
         return -1;
      } else {
         /* found further on, add my length to the distance */
         return last - first + 1 + res;
      }
   }

   public void recycling() {
      data.recycle();
      data = null;
   }

   public Direction flowDir() {
      return Direction.neutral;
   }

   public boolean isBoundary() {
      return false;
   }

   public boolean isEvent() {
      return false;
   }

   public int proceed() {
      StreamElem prevNeighbor = null;
      int ret = 0;


      for (StreamElem neighbor = next(Direction.down);
           (neighbor!=null) && (neighbor != prevNeighbor);
           neighbor = next(Direction.down)) {
         ret += neighbor.handleNewAdjacent(Direction.up, this);
         prevNeighbor = neighbor;
      }
      return ret;
   }

   /* returns true iff nextFrag is the next fragment in my segment */
   protected final boolean isNextSegmentFrag(DataFragment nextFrag) {
      return ((nextFrag.blockSegment && ! endOfSegment) || 
              (! nextFrag.blockSegment && ! blockSegment && 
                (segmentID == (nextFrag.segmentID + nextFrag.last - 
                                                    nextFrag.first + 1))));
   }

   /*
    * Try to migrate "length" bytes from the end of our object to
    * the begining of "se".  Return true if this is possible.
    */
   public boolean migrateBytesTo(StreamElem se, int length) {
      if (! (se instanceof DataFragment)) {
         return false;
      }
      DataFragment targetFrag = (DataFragment) se;
      /* do the frags point to contiguous data blocks? */
      if ((data != targetFrag.data) || (first != targetFrag.last + 1)) {
         return false;
      }

      // ensure compatible segmenting
      if (! targetFrag.isNextSegmentFrag(this)) {
         return false;
      }

      first += length;
      targetFrag.last += length;
      if (! blockSegment) {
         targetFrag.segmentID += length;
      }

      if ((last < first) || (targetFrag.first<0) || (targetFrag.segmentID<0)) {
         throw new RuntimeException("This shouldn't happen");
      }

      return true;
   }  

   public int handleNewAdjacent(Direction dir, StreamElem se) {
      if (dir.isDown()) {
         return 0;
      }

      /* try to merge with a following StreamElem */
      if (se instanceof DataFragment) {
         DataFragment nextFrag = (DataFragment) se;

         // ensure compatible segmenting
         if (isNextSegmentFrag(nextFrag)) {
            if ((nextFrag.data == data) && (nextFrag.last == first - 1)) {
               first = nextFrag.first;
               nextFrag.removeSelf();
               nextFrag.recycle();
               return -1;
            } else if (nextFrag.last-nextFrag.first+1 == 0) {
               if (nextFrag.endOfSegment) {
                  makeBlockEnd(nextFrag.segmentID);
                  nextFrag.removeSelf();
                  nextFrag.recycle();
                  return -1;
               } else {
                  throw new RuntimeException("This shouldn't happen");
               }
            }
         }
      }
      return 0;
   }

   /* Note: this only gets called when entering an IO */
   public boolean handleEntry(StreamAccessor sa) {
//System.out.println("DataFrag Entering " + sa + " at " + System.currentTimeMillis());
      return sa.handleEventEntry(this);
   }

   /* Note: this only gets called when exiting an IO */
   public boolean handleExit(StreamAccessor sa) {
//System.out.println("DataFrag Exiting " + sa + " at " + System.currentTimeMillis());
      return sa.handleEventExit(this);
   }

   public void makeBlock() {
      blockSegment = true;
      endOfSegment = false;
   }

   public void makeBlockEnd(int segmentID) {
      this.segmentID = segmentID;
      blockSegment = true;
      endOfSegment = true;
   }

   public int segmentID() {
      return segmentID;
   }

   public boolean isEndOfSegment() {
      return endOfSegment;
   }

   public boolean isBlock() {
      return blockSegment;
   }

   public void informOfPreviousSegmentID(int prevSegmentID) {
      if (! blockSegment) {
         segmentID = prevSegmentID + last - first + 1;
      }
   }

   public final void writeToRaw(OutputStream os) throws IOException {
      os.write(data.data, first, last - first + 1);
//      data.writeBytes(os, first, last);
   }
}
