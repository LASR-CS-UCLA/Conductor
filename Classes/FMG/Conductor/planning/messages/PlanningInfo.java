package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PlanningInfo extends PlanningMessage {

   private static Recycler recycler = new Recycler(PlanningInfo.class);

   public NodeID node = new NodeID();

   public static PlanningInfo getNewMessage(ConnID connID, NodeID addr) {
      PlanningInfo m = (PlanningInfo) recycler.getOne();
      m.initMessage(connID, addr);
      return m;
   }

   public static PlanningInfo getNewMessage(DataInputStream is) 
                                                     throws IOException {
      PlanningInfo m = (PlanningInfo) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   protected void initMessage(ConnID connID, NodeID addr) {
      initMessage(connID);
      node.copy(addr);
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);
      node.readSelf(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      node.writeSelf(os);
   }

   public String toString() {
      return "PlanningInfo(" + node + ")";
   }
}
