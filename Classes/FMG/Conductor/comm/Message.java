package FMG.Conductor.comm;

import java.io.*;

import FMG.Conductor.util.*;

public abstract class Message extends Recyclable {

   public abstract void receiveSelf(DataInputStream is) throws IOException;

   public abstract void sendSelf(DataOutputStream os) throws IOException;

   protected int readBytes(DataInputStream is, byte[] bytes, int maxLen) 
                                                       throws IOException {
      int len = is.readInt();

      if (len > maxLen) {
         throw new RuntimeException("Message.readBytes(): " + 
                                    "Received more bytes than could be read");
      }

      int pos = 0;
      while (pos < len) {
         pos += is.read(bytes, pos, len-pos);
      }
      return len;
   }

   protected void writeBytes(DataOutputStream os, byte[] bytes, int len) 
                                                   throws IOException {
      os.writeInt(len);
      os.write(bytes, 0, len);
   }

}
