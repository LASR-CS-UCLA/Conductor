package FMG.Conductor.sosp;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.planning.EnvMonitor;
import FMG.Conductor.planning.comm.PlanningOutputStream;

public class EnvMonitorExt extends EnvMonitor {

    public ProblemVectorNode PVN;

   static {
      PlanningOutputStream.addMessageClass(PlanInfo.class);
   }
    public EnvMonitorExt() {
	PVN=new ProblemVectorNode("",NodeID.getNewLocalID());
    }

   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID nextNode, 
                                    boolean isPlanner, boolean isRoot) {

       return PlanInfo.getNewMessage(connID, nodeID, prevNode, nextNode, 
					 isPlanner, isRoot,PVN);
   }

}
