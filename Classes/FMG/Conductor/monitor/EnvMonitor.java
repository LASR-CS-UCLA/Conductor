package FMG.Conductor.monitor;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;

public class EnvMonitor {

   private static EnvMonitor monitor;

   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID nextNode, 
                                    boolean isPlanner, boolean isRoot) {
      return PlanningInfo.getNewMessage(connID, nodeID, prevNode, nextNode, 
                                        isPlanner, isRoot);
   }

   public static void setMonitor(EnvMonitor newMonitor) {
      monitor = newMonitor;
   }

   public static EnvMonitor getMonitor() {
      return monitor;
   }

   public synchronized void registerOutputStream(NodeID nextNode, 
                                    BasicMessageOutputStream outputStream) {
   }

   public synchronized void unregisterOutputStream(
                                    BasicMessageOutputStream outputStream) {
   }

}
