package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.util.*;

public class DataBlock extends Recyclable {

//   private static Recycler recycler = new Recycler(DataBlock.class, 200);
   private static Recycler recycler = new Recycler(DataBlock.class);
   protected static final int MAX_LEN = 10240;

   byte[] data = new byte[MAX_LEN];

   public static DataBlock getNewMessage() {  
      return (DataBlock) recycler.getOne();
   }

   /* read exactly len bytes */
   int readBytes(InputStream is, int len) throws IOException {
      if (len > MAX_LEN) {
         throw new RuntimeException("Message.readBytes(): " +
                                    "Received more bytes than could be read");
      }

      int pos = 0;
      int readCount;
      while (pos < len) {
         readCount = is.read(data, pos, len-pos);
         if (readCount < 0) {
            throw new EOFException();
         }
         pos += readCount;
      }
      return len;
   }
   
   /* read whatever's there */
   int readBytes(InputStream is) throws IOException {
      int len = is.read(data, 0, MAX_LEN);
      if (len < 0) {
         throw new EOFException();
      }
      return len;
   }

   /* return number of bytes actually stored */
   public int storeBytes(byte[] bytes, int start, int len) {
      if (len > MAX_LEN) {
         len = MAX_LEN;
      }
      if (len > 0) {
         System.arraycopy(bytes, start, data, 0, len);
      }

      return len;
   }

   public void getBytes(byte[] bytes, int targetPos, int start, int len) {
      System.arraycopy(data, start, bytes, targetPos, len);
   }
   
   void writeBytes(OutputStream os, int first, int last) 
                                throws IOException {
      os.write(data, first, last - first + 1);
   }

   public String toString(int first, int last) {
      return new String(data, first, last-first+1);
   }

}
