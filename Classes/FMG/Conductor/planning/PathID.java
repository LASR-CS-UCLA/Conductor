package FMG.Conductor.planning;

import java.io.*;
import java.net.*;

public class PathID implements Serializable {
   private int node;
   private long time;
   private static int localAddress;

   static {
      try {
         byte address[] = InetAddress.getLocalHost().getAddress();
         localAddress = (address[0] << 24) | (address[1] << 16) + 
                        (address[2] << 8) + address[3];
      } catch (UnknownHostException e) {
         System.err.println("Couldn't get local host info: " + e);
         System.exit(1);
      }
   }

   public PathID() {
      node = localAddress;
      time = System.currentTimeMillis();
   }

   public PathID(DataInputStream is) throws IOException {
      node = is.readInt();
      time = is.readLong();
   }

   public void writeToStream(DataOutputStream os) throws IOException{
      os.writeInt(node);
      os.writeLong(time);
   }

   public int hashCode() {
      return (node ^ (int) time);
   }

   public boolean equals(Object o) {
      if ((o!=null) && (o instanceof PathID)) {
         PathID other = (PathID) o;
         return (node == other.node) && (time == other.time);
      } else {
         return false;
      }
   }

   public String toString() {
      return ("[" + node + "," + time + "]");
   }
}
