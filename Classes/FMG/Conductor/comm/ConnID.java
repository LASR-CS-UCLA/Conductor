package FMG.Conductor.comm;

import java.io.*;
import java.net.*;

public class ConnID implements Serializable {
   private static NodeID localID = NodeID.getNewLocalID();

   private NodeID node = new NodeID();
   private long time;

   public void makeNewUnique() {
      node.copy(localID);
      time = System.currentTimeMillis();
   }

   public void copy(ConnID other) {
      node.copy(other.node);
      time = other.time;
   }

   public ConnID duplicate() {
      ConnID cid = new ConnID();
      cid.copy(this);
      return cid;
   }

   public void readSelf(DataInputStream is) throws IOException {
      node.readSelf(is);
      time = is.readLong();
   }

   public void writeSelf(DataOutputStream os) throws IOException{
      node.writeSelf(os);
      os.writeLong(time);
   }

   public int hashCode() {
      return (node.hashCode() ^ (int) time);
   }

   public boolean equals(Object o) {
      if ((o!=null) && (o instanceof ConnID)) {
         ConnID other = (ConnID) o;
         return (node.equals(other.node)) && (time == other.time);
      } else {
         return false;
      }
   }

   public String toString() {
      return ("[" + node + "," + time + "]");
   }
}
