package FMG.ConductorExt.sosp.planner;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.monitor.*;
import FMG.Conductor.planning.comm.PlanningOutputStream;

public class EnvMonitorExt extends DefaultMonitor {

    public ProblemVectorNode PVN;

   static {
      PlanInfo.registerSelf();
   }
    public EnvMonitorExt() {
	PVN=new ProblemVectorNode("",NodeID.getNewLocalID());
    }

   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID prevInterface,
                                    NodeID nextNode, NodeID nextInterface,
                                    NodeID srcNode, int srcPort,
                                    NodeID dstNode, int dstPort,
                                    boolean isPlanner, boolean isRoot) {

       return PlanInfo.getNewMessage(connID, nodeID, 
                                     prevNode, prevInterface,
                                     nextNode, nextInterface, 
                                     isPlanner, isRoot,PVN);
   }

}
