package FMG.ConductorExt.sosp.planner;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.util.Recycler;

public class PlanInfo extends PlanningInfo {

   private static Recycler recycler = new Recycler(PlanInfo.class);

   ProblemVectorNode PVN;

   private static int messageID = 101;

   public static void registerSelf() {
      BasicMessageInputStream.registerMessagePrototype(
                                       (Message) recycler.getOne(), messageID);
   }

   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return PlanInfo.getNewMessage(is);
   }

   public static PlanInfo getNewMessage(ConnID connID, NodeID addr, 
                                        NodeID prev, NodeID interfaceToPrev,
                                        NodeID next, NodeID interfaceToNext,
                                        boolean isPlanner, boolean isRoot,
                                        ProblemVectorNode pvn) {
      PlanInfo pi = (PlanInfo) recycler.getOne();
      pi.initMessage(connID, addr, prev, 
                     interfaceToPrev, next, interfaceToNext, 
                     isPlanner, isRoot);
      pi.PVN = pvn;
      return pi;
   }

   public static PlanningInfo getNewMessage(DataInputStream is) 
                                                      throws IOException {
      PlanInfo pi = (PlanInfo) recycler.getOne();
      pi.receiveSelf(is);
      return pi;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);
      PVN = new ProblemVectorNode();
      PVN.receiveSelf(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      PVN.sendSelf(os);
   }

   public String toString() {
      return "PlanInfo(" + node + ")";
   }

}
