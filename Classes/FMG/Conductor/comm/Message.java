package FMG.Conductor.comm;

import java.io.*;
import java.net.*;

public abstract class Message {

   public Message() {
      super();
   }

   public Message(DataInputStream is) throws IOException {
      this();
   }

   public void writeToStream(DataOutputStream os) throws IOException {
   }

   protected byte[] readBytes(DataInputStream is) throws IOException {
      int len = is.readInt();
      byte[] bytes = new byte[len];
      int pos = 0;
      while (pos < bytes.length) {
         pos += is.read(bytes, pos, bytes.length-pos);
      }
      return bytes;
   }

   protected void writeBytes(DataOutputStream os, byte[] bytes) 
                                                   throws IOException {
      os.writeInt(bytes.length);
      os.write(bytes, 0, bytes.length);
   }

   protected InetAddress readInetAddress(DataInputStream is) 
                                                throws IOException {
      byte[] buf = new byte[4];
      is.read(buf, 0, 4);

      String addr = "" + ((int) buf[0] & 0xFF) + "." + 
                         ((int) buf[1] & 0xFF) + "." +
                         ((int) buf[2] & 0xFF) + "." + 
                         ((int) buf[3] & 0xFF);
      return InetAddress.getByName(addr);
   }

   protected void writeInetAddress(DataOutputStream os, InetAddress addr) 
                                                  throws IOException {
      byte[] buf = addr.getAddress();
      os.write(buf, 0, 4);
   }

}
