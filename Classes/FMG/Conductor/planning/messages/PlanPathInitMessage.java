package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PlanPathInitMessage extends PlanningMessage {

   private static Recycler recycler = new Recycler(PlanPathInitMessage.class);

   public NodeID nextNode = new NodeID();

   public static PlanPathInitMessage getNewMessage(ConnID connID, NodeID addr) {
      PlanPathInitMessage m = (PlanPathInitMessage) recycler.getOne();
      m.initMessage(connID, addr);
      return m;
   }

   public static PlanPathInitMessage getNewMessage(DataInputStream is) 
                                                        throws IOException {
      PlanPathInitMessage m = (PlanPathInitMessage) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   protected void initMessage(ConnID connID, NodeID addr) {
      initMessage(connID);

      nextNode.copy(addr);
   }

   public void reclaimMessage() {
      recycler.reclaim(this);
   }
   
   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);
      nextNode.readSelf(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      nextNode.writeSelf(os);
   }
}
