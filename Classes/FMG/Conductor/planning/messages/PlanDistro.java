package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;
import java.util.Vector;
import java.util.Enumeration;

import FMG.Conductor.planning.PathID;

public class PlanDistro extends PlanningMessage {

   protected Vector nodes = new Vector();

   public PlanDistro(PathID pathID) {
      super(pathID);
   }

   public PlanDistro(DataInputStream is) throws IOException {
      super(is);

      int num = is.readInt();
      for (int i=0; i<num; i++) {
         nodes.addElement(readInetAddress(is));
      }
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      int num = nodes.size();
      os.writeInt(num);
      for (int i=0; i<num; i++) {
         writeInetAddress(os, (InetAddress) nodes.elementAt(i));
      }
   }

   public void addNode(InetAddress addr) {
      nodes.addElement(addr);
   }

   public Enumeration getNodes() {
      return nodes.elements();
   }
}
