package FMG.Conductor.monitor;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;

public class DefaultMonitor extends EnvMonitor {

   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID nextNode, 
                                    boolean isPlanner, boolean isRoot) {
      return PlanningInfo.getNewMessage(connID, nodeID, prevNode, nextNode, 
                                        isPlanner, isRoot);
   }

   public synchronized void registerOutputStream(NodeID nextNode, 
                                    BasicMessageOutputStream outputStream) {
   }

   public synchronized void unregisterOutputStream(
                                    BasicMessageOutputStream outputStream) {
   }

   public synchronized void registerDatapath(ConnID connID, NodeID nextNode, 
                                             LinkParams request) {
   }

   public synchronized void unregisterDatapath(ConnID connID,  
                                                   NodeID nextNode) {
   }

}
