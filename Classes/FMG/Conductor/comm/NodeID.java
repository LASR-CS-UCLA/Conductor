package FMG.Conductor.comm;

import java.net.*;
import java.io.*;

public class NodeID {
   private byte[] address;
   private InetAddress inaddr;

   public NodeID(InetAddress addr) {
      address = addr.getAddress();
      inaddr = addr;
   }

   public NodeID(DataInputStream is) throws IOException {
      this();
      readSelf(is);
   }

   public NodeID() {
      address = new byte[4];
      for (int i=0; i<4; i++) {
         address[i]=0;
      }
   }

   /* addr should be in host byte order */
   public NodeID(long addr) {
      for (int i=3; i>=0; i++) {
         address[i]= (byte) (addr & 0xFF);
         addr = addr / 256;
      }
   }

   public static NodeID getNewLocalID() {
      try {
         return new NodeID(InetAddress.getLocalHost());
      } catch (UnknownHostException e) {
         throw new RuntimeException("Couldn't get local address.");
      }
   }

   public boolean isLoopback() {
      return (address[0] == 127);
   }

   public void copy(NodeID other) {
      address[0] = other.address[0];
      address[1] = other.address[1];
      address[2] = other.address[2];
      address[3] = other.address[3];

      // invalidata cached InetAddress object
      inaddr = null;
   }

   public NodeID duplicate() {
      NodeID other = new NodeID();
      other.copy(this);
      return other;
   }

   public InetAddress getAddress() {
      try {
         if (inaddr == null) {
            inaddr = InetAddress.getByName(toString());
         }
         return inaddr;
      } catch (UnknownHostException e) {
         throw new RuntimeException("Couldn't make InetAddress object " +
                                    "from IP address.");
      }
   }

   public void readSelf(DataInputStream is) throws IOException {
      int pos = 0;

      while (pos < 4) {
         pos += is.read(address, pos, 4-pos);
      }

      // invalidata cached InetAddress object
      inaddr = null;
   }

   public void writeSelf(DataOutputStream os) throws IOException {
      os.write(address, 0, 4);
   }

   public String toString() {
      return "" + ((int) address[0] & 0xFF) + "." +
                  ((int) address[1] & 0xFF) + "." +
                  ((int) address[2] & 0xFF) + "." +
                  ((int) address[3] & 0xFF);
   }

   public long longValue() {
      long result = 0;

      for (int i=0; i<4; i++) {
         result = address[i] + (result * 256);
      }

      return result;
   }

   public int hashCode() {
      return (address[0] << 24) | (address[1] << 16) +
             (address[2] << 8) + address[3];
   }

   public boolean equals(Object o) {
      if (o==null) {
         return false;
      }

      if (o instanceof NodeID) {
         NodeID other = (NodeID) o;
         return ((address[0] == other.address[0]) && 
                 (address[1] == other.address[1]) &&
                 (address[2] == other.address[2]) &&
                 (address[3] == other.address[3]));
      } else if (o instanceof InetAddress) {
         return getAddress().equals(o);
      } else {
         return false;
      }
   }

   public boolean isNull() {
      return ((address[0] == 0) && (address[1] == 0) &&
              (address[2] == 0) && (address[3] == 0));
   }
}
