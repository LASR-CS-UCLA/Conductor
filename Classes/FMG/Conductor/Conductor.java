package FMG.Conductor;

import java.io.*;
import java.util.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.util.Debug;

public class Conductor {
   public static int debugLevel = 0;

   public static void main(String[] args) {
      (new Conductor()).go(args);
   }

   void handleConfigFile() {
      /* read the properties file */
      Properties props = new Properties();
      try {
         File propFile = new File("Conductor.properties");
         FileInputStream fis = new FileInputStream(propFile);
         props.load(fis);
      } catch (IOException e) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("No config file?  Using default " + 
                          "environment monitor and planner");
            Path.setEnvMonitor(new EnvMonitor());
            Planner.setPlannerClass(StaticPlanner.class);
         }
         return;
      }

      /* Set up the current monitor and planner */
      try {
         Class plannerClass = 
                Class.forName(props.getProperty("PlannerClass"));
         Class monitorClass = 
                Class.forName(props.getProperty("MonitorClass"));
         EnvMonitor monitor = (EnvMonitor) monitorClass.newInstance();

         Path.setEnvMonitor(monitor);
         Planner.setPlannerClass(plannerClass);
      } catch (Exception e) {
         System.out.println("Failure loading environment monitor " + 
                            "and planner ...");
         e.printStackTrace();
         System.exit(1);
      }
   }

   void initialize(String[] args) {
      int i = 0;

      /* set the verbosity level */
      if ((args.length > i) && args[i].startsWith("-v")) {
         Debug.setLevel(args[i].length() - 1);
         i++;
      }

      handleConfigFile();

      /* Get ready to handle planning paths */
      PlanCommMgr pcm = new PlanCommMgr();
      Path.setPlanCommMgr(pcm);

      /* Start accepting streams from other Conductor nodes */
      ConductorServer.createAndStart();

      /* If the user specified a port, intercept that port */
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
