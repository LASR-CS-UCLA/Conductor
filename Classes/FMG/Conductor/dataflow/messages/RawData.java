package FMG.Conductor.dataflow.messages;

import java.io.*;

public class RawData extends DataFlowMessage {

   private static final int MAX_SIZE = 900;

   public byte[] data = new byte[MAX_SIZE];
   int len;

   protected RawData() {
      super();
   }

   public RawData(DataInputStream is) throws IOException {
      this((InputStream) is);
   }

   public RawData(InputStream is) throws IOException {
      len = is.read(data,0,MAX_SIZE);
   }

   public void writeToStream(OutputStream os) throws IOException {
      os.write(data,0,len);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      writeToStream((OutputStream) os);
   }

   public String toString() {
      return "RawData[" + new String(data,0,len) + "]";
   }
}
