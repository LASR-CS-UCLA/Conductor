package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PlanPathInit extends PlanningMessage {

   private static Recycler recycler = new Recycler(PlanPathInit.class);

   public NodeID nextNode = new NodeID();

   private static int messageID = -1;
   
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }
   
   public Message readNewMessage(DataInputStream is) throws IOException {
      return PlanPathInit.getNewMessage(is);
   }
   
   public static PlanPathInit getNewMessage(ConnID connID, NodeID addr) {
      PlanPathInit m = (PlanPathInit) recycler.getOne();
      m.initMessage(connID, addr);
      return m;
   }

   public static PlanPathInit getNewMessage(DataInputStream is) 
                                                        throws IOException {
      PlanPathInit m = (PlanPathInit) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   protected void initMessage(ConnID connID, NodeID addr) {
      initMessage(connID);

      nextNode.copy(addr);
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
