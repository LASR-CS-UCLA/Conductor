package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PlanningInfo extends PlanningMessage {

   private static Recycler recycler = new Recycler(PlanningInfo.class);

   boolean isPlanner;
   boolean isRoot;
   public NodeID node = new NodeID();
   public NodeID nextNode = new NodeID();
   public NodeID prevNode = new NodeID();

   private static int messageID = -1;
   
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }
   
   public Message readNewMessage(DataInputStream is) throws IOException {
      return PlanningInfo.getNewMessage(is);
   }
   
   public static PlanningInfo getNewMessage(ConnID connID, NodeID addr, 
                                            NodeID prev, NodeID next, 
                                            boolean isPlanner, boolean isRoot) {
      PlanningInfo m = (PlanningInfo) recycler.getOne();
      m.initMessage(connID, addr, prev, next, isPlanner, isRoot);
      return m;
   }

   public static PlanningInfo getNewMessage(DataInputStream is) 
                                                     throws IOException {
      PlanningInfo m = (PlanningInfo) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   protected void initMessage(ConnID connID, NodeID addr, 
                              NodeID prev, NodeID next,
                              boolean isPlanner, boolean isRoot) {
      initMessage(connID);
      node.copy(addr);
      prevNode.copy(prev);
      nextNode.copy(next);
      this.isPlanner = isPlanner;
      this.isRoot = isRoot;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);
      node.readSelf(is);
      prevNode.readSelf(is);
      nextNode.readSelf(is);
      isRoot = is.readBoolean();
      isPlanner = is.readBoolean();
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      node.writeSelf(os);
      prevNode.writeSelf(os);
      nextNode.writeSelf(os);
      os.writeBoolean(isRoot);
      os.writeBoolean(isPlanner);
   }

   public String toString() {
      return "PlanningInfo(" + node + ")";
   }
}
