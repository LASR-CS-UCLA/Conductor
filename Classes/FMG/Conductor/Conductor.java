package FMG.Conductor;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.dataflow.comm.*;

public class Conductor {
   public static int debugLevel = 0;

   public static void main(String[] args) {
      (new Conductor()).go(args);
   }

   public static void debug(int level, String msg, boolean newline) {
      if (level <= debugLevel) {
         if (newline) {
            System.out.println(msg);
         } else {
            System.out.print(msg);
         }
      }
   }

   public static void debug(int level, String msg) {
      if (level <= debugLevel) {
         System.out.println(msg);
      }
   }

   void initialize(String[] args) {
      int i = 0;

      if ((args.length > i) && args[i].startsWith("-v")) {
         debugLevel = args[i].length() - 1;
         i++;
      }

      PlanCommMgr pcm = new PlanCommMgr();
      Path.setPlanCommMgr(pcm);

      DataConnectionAcceptor.createAndStart();
      if (args.length > i) {
         Interceptor.createAndStart(Integer.parseInt(args[i]));
      }
   }

   void go(String[] args) {
      initialize(args);

      System.out.println("Ready for incoming connections");
   }
}
