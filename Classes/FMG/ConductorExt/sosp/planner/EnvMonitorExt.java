package FMG.Conductor.sosp;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.planning.EnvMonitor;
import FMG.Conductor.planning.comm.PlanningOutputStream;

public class EnvMonitorExt extends EnvMonitor {

   static {
      PlanningOutputStream.addMessageClass(PlanInfo.class);
   }

   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID nextNode, 
                                    boolean isPlanner, boolean isRoot) {
       ProblemVectorNode PVN=new ProblemVectorNode("LocalInfo",
						   prevNode,
						   nodeID,
						   nextNode);
       return PlanInfo.getNewMessage(connID, nodeID, prevNode, nextNode, 
					 isPlanner, isRoot,PVN);
   }

}
