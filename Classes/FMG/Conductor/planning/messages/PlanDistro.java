package FMG.Conductor.planning.messages;

import java.io.*;
import java.util.Vector;
import java.util.Enumeration;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PlanDistro extends PlanningMessage {

   protected Vector nodes = new Vector();

   private static Recycler recycler = new Recycler(PlanDistro.class);

   public static PlanDistro getNewMessage(ConnID connID) {
      PlanDistro m = (PlanDistro) recycler.getOne();
      m.initMessage(connID);
      return m;
   }

   public static PlanDistro getNewMessage(DataInputStream is) 
                                                     throws IOException {
      PlanDistro m = (PlanDistro) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public PlanDistro duplicate() {
      PlanDistro m = (PlanDistro) recycler.getOne();
      m.initMessage(this.connID);

      int num = nodes.size();
      for (int i=0; i<num; i++) {
         m.nodes.addElement(nodes.elementAt(i));
      }

      return m;
   }

   public void reclaimMessage() {
      nodes.removeAllElements();
      recycler.reclaim(this);
   }
   
   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);

      int num = is.readInt();
      for (int i=0; i<num; i++) {
         nodes.addElement(new NodeID(is));
      }
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      int num = nodes.size();
      os.writeInt(num);
      for (int i=0; i<num; i++) {
         ((NodeID) nodes.elementAt(i)).writeSelf(os);
      }
   }

   public void addNode(NodeID addr) {
      nodes.addElement(addr);
   }

   public Enumeration getNodes() {
      return nodes.elements();
   }
}
