package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class RawData extends DataFlowMessage {

   private static Recycler recycler = new Recycler(RawData.class);
   protected static final int MAX_LEN = 1024;

   byte[] data = new byte[MAX_LEN];
   int len;

   public static RawData getNewMessage() {  
      return (RawData) recycler.getOne();
   }
   
   public static RawData getNewMessage(DataInputStream is) throws IOException {
      RawData m = (RawData) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }
 
   public void receiveSelf(DataInputStream is) throws IOException {
      len = readBytes(is, data, MAX_LEN);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      writeBytes(os, data, len);
   }

   public void readRawBytes(InputStream is) throws IOException {
      try {
         len = is.read(data, 0, MAX_LEN);
         if (len < 0) {
            throw new EOFException();
         }
      } catch (InterruptedIOException e) {
         len = e.bytesTransferred;
      }
   }

   public void writeRawBytes(OutputStream os) throws IOException {
      os.write(data, 0, len);
   }

   public void writeRemainingRawBytes(OutputStream os, int offset) 
                                                      throws IOException {
      os.write(data, offset, len-offset);
   }

   public String toString() {
      return "RawData[" + new String(data) + "]";
   }
}
