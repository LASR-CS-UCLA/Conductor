package FMG.Conductor;

import java.io.*;
import java.util.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.util.Debug;

public class Conductor {
   private static Properties props = new Properties();

   public static void main(String[] args) {
      (new Conductor()).go(args);
   }

   static {
      readPropertiesFile();
   }

   public static int getIntProperty(String name, int defaultValue) {
      String value = props.getProperty(name);
      if (value == null) {
         return defaultValue;
      } else {
         return Integer.parseInt(value);
      }
   }

   public static String getProperty(String name) {
      return props.getProperty(name);
   }

   public static String getProperty(String name, String defaultValue) {
      return props.getProperty(name, defaultValue);
   }

   public static void readPropertiesFile() {
      /* read the properties file */
      try {
         File propFile = new File("Conductor.properties");
         FileInputStream fis = new FileInputStream(propFile);
         props.load(fis);
      } catch (IOException e) { }
   }

   public void setupPlanner() {
      String plannerName = props.getProperty("PlannerClass");
      if (plannerName == null) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("Using default planner");
         }
         Planner.setPlannerClass(StaticPlanner.class);
      } else {
         try {
            Class plannerClass = Class.forName(plannerName);
            Planner.setPlannerClass(plannerClass);
         } catch (Exception e) {
            System.out.println("Failure loading planner");
            e.printStackTrace();
            System.exit(1);
         }
      }
   }

   public void setupMonitor() {
      String monitorName = props.getProperty("MonitorClass");

      if (monitorName == null) {
         Path.setEnvMonitor(new EnvMonitor());
         if (Debug.level > Debug.WARNING) {
            Debug.println("Using default environment monitor");
         }
      } else {
         try {
            Class monitorClass = Class.forName(monitorName);
            EnvMonitor monitor = (EnvMonitor) monitorClass.newInstance();
            Path.setEnvMonitor(monitor);
         } catch (Exception e) {
            System.out.println("Failure loading environment monitor");
            e.printStackTrace();
            System.exit(1);
         }
      }
   }

   void initialize(String[] args) {
      int i = 0;

      /* set the verbosity level */
      if ((args.length > i) && args[i].startsWith("-v")) {
         Debug.setLevel(args[i].length() - 1);
         i++;
      }

      setupPlanner();
      setupMonitor();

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
