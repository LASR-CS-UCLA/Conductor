package FMG.Conductor.dataflow.messages;

import java.io.*;

public class RawData extends DataFlowMessage {

   byte[] data;

   protected RawData() {
      super();
   }

   public RawData(byte[] buf, int offset, int len) throws IOException {
      super();
      setData(buf, offset, len);
   }

   public RawData(DataInputStream is) throws IOException {
      super(is);
      data = readBytes(is);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      writeBytes(os,data);
   }

   public void setData(byte[] bytes, int offset, int len) {
      data = new byte[len];
      System.arraycopy(bytes, offset, data, 0, len);
   }

   public byte[] getData() {
      return data;
   }

   public String toString() {
      return "RawData[" + new String(data) + "]";
   }
}
