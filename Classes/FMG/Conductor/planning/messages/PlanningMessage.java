package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.PathID;

public abstract class PlanningMessage {

   public PathID pathID;

   protected PlanningMessage(PathID pathID) {
      super();
      this.pathID = pathID;
   }

   public PlanningMessage(DataInputStream is) throws IOException {
      super();
      pathID = new PathID(is);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      pathID.writeToStream(os);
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
