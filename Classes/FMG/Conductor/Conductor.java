package FMG.Conductor;

import java.io.*;
import java.util.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.monitor.EnvMonitor;
import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.util.Debug;
import FMG.Conductor.util.Measure;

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
         EnvMonitor.setMonitor(new EnvMonitor());
         if (Debug.level > Debug.WARNING) {
            Debug.println("Using default environment monitor");
         }
      } else {
         try {
            Class monitorClass = Class.forName(monitorName);
            EnvMonitor monitor = (EnvMonitor) monitorClass.newInstance();
            EnvMonitor.setMonitor(monitor);
         } catch (Exception e) {
            System.out.println("Failure loading environment monitor");
            e.printStackTrace();
            System.exit(1);
         }
      }
   }

   private void usage() {
      System.out.println("Usage:  Conductor [-v] [-m] [<port>]");
      System.out.println("");
      System.out.println("Notes:");
      System.out.println("     <port> is the port number to intercept.");
      System.out.println("           - must be last on the command line");
      System.out.println("           - only one port may be specified");
      System.out.println("           - must be root if port is speficied");
      System.out.println("     -v: verbose mode");
      System.out.println("           - more v's give more verbosity");
      System.out.println("     -m: measurement mode");
   }

   private void initialize(String[] args) {
      int i = 0;
      int debugLevel = 0;
      boolean measure = false;

      /* look for options */
      while ((i < args.length) && args[i].startsWith("-")) {

         char[] buf = new char[args[i].length()-1];
         args[i].getChars(1, args[i].length(), buf, 0);
         for (int j=0; j<buf.length; j++) {
            switch (buf[j]) {
               case 'v': 
                  debugLevel++;
                  break;
               case 'm':
                  measure = true;
                  break;
               case '?':
                  usage();
                  System.exit(0);
               default:
                  System.err.println("Invalid option: " + buf[j]);
                  System.exit(1);
            }
         }

         i++;
      }

      if (debugLevel > 0) {
         Debug.println("Verbosity level: " + debugLevel);
      }
      Debug.setLevel(debugLevel);

      if (measure) {
         if (debugLevel > 0) {
            Debug.println("Measurement mode is ON");
         }
         Measure.turnOn();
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
