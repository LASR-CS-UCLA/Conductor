package FMG.Conductor.monitor;

import FMG.Conductor.Conductor;
import FMG.Conductor.util.Debug;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;

public abstract class EnvMonitor {

   private static EnvMonitor monitor;

   static {
      String monitorName = Conductor.getProperty("MonitorClass");

      if (monitorName == null) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("Using default environment monitor");
         }
         monitor = new DefaultMonitor();
      } else {
         try {
            Class monitorClass = Class.forName(monitorName);
            monitor = (EnvMonitor) monitorClass.newInstance();
         } catch (Exception e) {
            System.out.println("Failure loading environment monitor");
            e.printStackTrace();
            System.exit(1);
         }
      }
   }

   public static EnvMonitor getMonitor() {
      return monitor;
   }

   public abstract PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                             NodeID prevNode, NodeID nextNode, 
                                             boolean isPlanner, 
                                             boolean isRoot);

   public abstract synchronized void registerOutputStream(NodeID nextNode, 
                                    BasicMessageOutputStream outputStream);

   public abstract synchronized void unregisterOutputStream(
                                    BasicMessageOutputStream outputStream);

   public abstract synchronized void registerDatapath(ConnID connID, 
                                                      NodeID nextNode, 
                                                      LinkParams request);

   public abstract synchronized void unregisterDatapath(ConnID connID,  
                                                        NodeID nextNode);

}
