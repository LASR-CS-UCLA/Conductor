package FMG.Conductor;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.util.Debug;

public class Conductor {
   public static int debugLevel = 0;

   public static void main(String[] args) {
      (new Conductor()).go(args);
   }

   void initialize(String[] args) {
      int i = 0;

      if ((args.length > i) && args[i].startsWith("-v")) {
         Debug.setLevel(args[i].length() - 1);
         i++;
      }

      // Set up monitoring and planning
      Path.setEnvMonitor(new EnvMonitor());
      Planner.setPlannerClass(StaticPlanner.class);

      PlanCommMgr pcm = new PlanCommMgr();
      Path.setPlanCommMgr(pcm);

      ConductorServer.createAndStart();
      if (args.length > i) {
         Interceptor.createAndStart(Integer.parseInt(args[i]));
      }
   }

   void go(String[] args) {
      try {
         initialize(args);
      } catch (RuntimeException e) {
         e.printStackTrace();
      }

      System.err.println("Ready for incoming connections");
   }
}
