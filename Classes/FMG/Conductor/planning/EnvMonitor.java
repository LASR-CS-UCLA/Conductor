package FMG.Conductor.planning;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;

public class EnvMonitor {

   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID nextNode, 
                                    boolean isPlanner, boolean isRoot) {
      return PlanningInfo.getNewMessage(connID, nodeID, prevNode, nextNode, 
                                        isPlanner, isRoot);
   }

}
