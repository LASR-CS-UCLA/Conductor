package FMG.Conductor.extensions.sosp.planner;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.util.Recycler;

public class PlanInfo extends PlanningInfo {
   ProblemVectorNode PVN;

   public static PlanInfo getNewMessage(ConnID connID, NodeID addr, 
                                        NodeID prev, NodeID next, 
                                        boolean isPlanner, boolean isRoot,
                                        ProblemVectorNode pvn) {
      PlanInfo pi = new PlanInfo();
      pi.initMessage(connID, addr, prev, next, isPlanner, isRoot);
      pi.PVN = pvn;
      return pi;
   }

   public static PlanningInfo getNewMessage(DataInputStream is) 
                                                      throws IOException {
      PlanInfo pi = new PlanInfo();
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

   public void recycle() {
   }

   public String toString() {
      return "PlanInfo(" + node + ")";
   }

}
