package FMG.ConductorExt.iface;

import java.io.*;

import FMG.Conductor.util.*;
import FMG.Conductor.iface.Interface;
import FMG.Conductor.dataflow.IOManager;

public class CommandLineInterface extends Interface {
   protected BufferedReader in = new BufferedReader(
                                          new InputStreamReader(System.in));

   private void setupThread(Thread myThread) {
      myThread.setPriority(Thread.MIN_PRIORITY);
      if (Debug.on) {
         myThread.setName("CommandLineInterface");
      }
   }

   protected void runInterface() {
      setupThread(Thread.currentThread());
      System.out.println("Ready for incoming connections");
      try {
         while (true) {
            String s = in.readLine();

            if (s.equals("q") || s.equals("quit")) {
               System.exit(0);

            } else if (s.startsWith("v") || s.startsWith("V")) {
               if (! Debug.on) {
                  System.out.println("Debugging not enabled, " + 
                                     "verbosity not set!"); 
                  continue;
               }

               String arg = ((s.startsWith("v ") || s.startsWith("V ")) ? 
                                       s.substring(2) : s.substring(1));
               try {
                  int equalsPos = arg.indexOf("=");
                  if (equalsPos == -1) {
                     int newVerbosity = Integer.parseInt(arg);
                     Debug.setLevel(newVerbosity);
                     Debug.println("Verbosity level is now " + newVerbosity);
                  } else {
                     String module = arg.substring(0, equalsPos);
                     int newVerbosity = Integer.parseInt(
                                          arg.substring(equalsPos+1, 
                                                        arg.length()));
                     Debug.setLevel(module, newVerbosity);
                  }
               } catch (NumberFormatException e) {
                  System.out.println("Couldn't parse arg.  " + 
                                     "How much verbosity?");
               }

            } else if (s.startsWith("m")) {
               String arg = (s.startsWith("m ") ? s.substring(2) : 
                                                  s.substring(1));
               if (arg.equalsIgnoreCase("off")) {
                  Measure.turnOff();
                  System.out.println("Measurement mode off");
               } else if (arg.length() == 0) {
                  Measure.turnOn(null);   // turn everything on
                  System.out.println("All measurements enabled");
               } else {
                  Measure.turnOn(arg);
                  System.out.println("Measurement mode enabled");
               }

            } else if (s.equals("threads")) {

               Thread[] tarray = new Thread[100];
               int numThreads = Thread.enumerate(tarray);

               for (int i=0; i<numThreads; i++) {
                  System.out.println(">>>>> " + tarray[i].toString());
               }

            } else if (s.equals("datapaths")) {
               IOManager.dumpAllDatapaths();

            } else if (s.equals("gc")) {
               System.gc();
               System.out.println("Garbage collection done.");

            } else if (s.equals("threadkill")) {
               ThreadRecycler.killUnusedThreads();
               System.out.println("Done.");

            } else if (s.equals("r")) {
               Recycler.dumpRecyclingInfo();

            } else if (s.startsWith("?") || s.startsWith("h")) {
               System.out.println("Available commands:");
               System.out.println("   v <level>    - set verbosity to <level>");
               System.out.println("   m <mask>     - enable measurements");
               System.out.println("   m off        - disable measurements");
               System.out.println("   r            - display recycling status");
               System.out.println("   threads      - print threads");
               System.out.println("   threadkill   - kill all cached threads");
               System.out.println("   datapaths    - dump datapaths");
               System.out.println("   gc           - run garbage collection");
               System.out.println("   q (or quit)  - shutdown Conductor");
               System.out.println("   ? (or h)     - print this message");

            } else {
               System.out.println("Huh?");
            }
         }
      } catch (IOException e) {
         System.out.println("Exiting on EOF");
         System.exit(0);
      }
   }
}
