package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

public class DataSegment extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(DataSegment.class);

   DataBlock data;
   int first; /* position of first byte */
   int last; /* position of last byte */

   public static DataSegment getNewMessage() throws IOException {
      DataSegment ds = (DataSegment) recycler.getOne();
      ds.data = DataBlock.getNewMessage();
      ds.first = 0;
      ds.last = 0;
      return ds;
   }

   public static DataSegment getNewMessage(DataInputStream is) 
                                                throws IOException {
      DataSegment ds = (DataSegment) recycler.getOne();
      ds.receiveSelf(is);
      return ds;
   }

   public static DataSegment getNewMessage(byte[] bytes, int start, int len) {
      DataSegment ds = (DataSegment) recycler.getOne();
      ds.data = DataBlock.getNewMessage();
      ds.first = 0;
      len = ds.data.storeBytes(bytes, start, len);
      ds.last = len - 1;
      return ds;
   }

   /* creat a segment from the tail of another one */
   public DataSegment getTail(int length) {
      DataSegment ds = (DataSegment) recycler.getOne();
      ds.data = data;
      ds.data.retain();  /* don't recycle until this object is recycled */
      ds.first = last-length+1;
      ds.last = last;
      return ds;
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

   /* truncate to indicated length */
   public void truncate(int len) {
      last = first + len - 1;
   }

   /* truncate by indicated ammount */
   public void truncateBy(int len) {
      last -= len;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      int len = is.readInt();
      data = DataBlock.getNewMessage();
      data.readBytes(is, len);
      first = 0;
      last = len - 1;
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      os.writeInt(last - first + 1);
      data.writeBytes(os, first, last);
   }

   public void readRawBytes(InputStream is) throws IOException {
      first = 0;
      last = data.readBytes(is) - 1;
   }

   public void writeRawBytes(OutputStream os) throws IOException {
      data.writeBytes(os, first, last);
   }

   public String toString() {
      /* create a string buffer of approximately the right size */
      StringBuffer sb = new StringBuffer(last - first + 20);

      sb.append("DataSegment[");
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

   public void proceed() {
      StreamElem se = next(Direction.down);
      /* try to merge with a following StreamElem */
      if (se instanceof DataSegment) {
         DataSegment nextSeg = (DataSegment) se;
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

}
