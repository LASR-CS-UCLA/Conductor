package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

public class DataFragment extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(DataFragment.class);

   /* For debugging only */
   private static int tensSent = 0;
   private static int numSent = 0;
   private static int tensReceived = 0;
   private static int numReceived = 0;

   DataBlock data;
   int first; /* position of first byte */
   int last; /* position of last byte */

   /* used for encoding and decoding booleans for transmission */
   private static final byte IS_SEGMENTED = 0x1;
   private static final byte IS_EOS       = 0x2;

   /*
    * True if this is a real segment.  False if this is a bunch of 
    * unsegmented bytes.
    */
   protected boolean segmented;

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
      if ((len <=0) || (start < 0)) {
         throw new RuntimeException("This shouldn't happen");
      }

      DataFragment df = (DataFragment) recycler.getOne();
      df.data = DataBlock.getNewMessage();
      df.first = 0;
      len = df.data.storeBytes(bytes, start, len);
      df.last = len - 1;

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
      df.segmented = segmented;
      df.segmentID = segmentID;
      df.endOfSegment = endOfSegment;

      // Truncate original fragment
      last = first + length - 1;

      // fix reliability attributes of original fragment
      if (segmented) {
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
      byte flags = is.readByte();

      /* interpret flags, and decode related data */
      segmented = ((flags & IS_SEGMENTED) > 0);
      endOfSegment = ((flags & IS_EOS) > 0);
      if (segmented && endOfSegment) {
         segmentID = is.readInt();
      }

      /* get the data */
      int len = is.readInt();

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
      byte flags = (byte) ((endOfSegment ? IS_EOS : 0) | 
                           (segmented ? IS_SEGMENTED : 0));

      if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
         numSent++;
         if (numSent == 10) {
            numSent=0;
            tensSent++;
            System.out.println("Sent " + tensSent + "0 messages");
         }
      }

      os.writeByte(flags);

      if (segmented && endOfSegment) {
         os.writeInt(segmentID);
      }

      /* send data */
      os.writeInt(last - first + 1);
      data.writeBytes(os, first, last);
   }

   public void readRawBytes(InputStream is) throws IOException {
      first = 0;
      last = data.readBytes(is) - 1;

      segmented = false;
      endOfSegment = true;
   }

   public void writeRawBytes(OutputStream os) throws IOException {
      data.writeBytes(os, first, last);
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
      sb.append(Debug.printableString(data.data, first, last));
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

   /* 
    * Try to migrate "length" bytes from the end of our object to
    * the begining of "se".  Return true if this is possible.
    */
   public boolean migrateDataTo(StreamElem se, int length) {
      if (! (se instanceof DataFragment)) {
         return false;
      }
      DataFragment nextFrag = (DataFragment) se;
// TODO: ensure compatible segmentation before combining
// TODO: when combining, fix segment ids
      if ((data == nextFrag.data) && (last == nextFrag.first - 1)) {
         last -= length;
         nextFrag.first -= length;

         if ((last < first) || (nextFrag.first <0)) {
            throw new RuntimeException("This shouldn't happen");
         }

         return true;
      } else {
         return false;
      }
   }

   public void proceed() {
      StreamElem se = next(Direction.down);
      /* try to merge with a following StreamElem */
// TODO: ensure compatible segmentation before combining
// TODO: when combining, fix segment ids
      if (se instanceof DataFragment) {
         DataFragment nextSeg = (DataFragment) se;
         if ((data == nextSeg.data) && (last == nextSeg.first - 1)) {
            nextSeg.first = first;
            removeSelf();
            recycle();
         }

      /* if someone downstream was moving upstream, let it proceed */
      } else {
         while ((!se.isBoundary()) && (se.flowDir().isUp())) {
            se.proceed();
            se = next(Direction.down);
         }
      }
   }

   public void setSegment(int segmentID, boolean endOfSegment) {
      this.segmentID = segmentID;
      segmented = true;
      endOfSegment = endOfSegment;
   }

   public int nextSegmentID() {
      return segmentID + 1;
   }

}
