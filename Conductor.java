import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;

public class Conductor {
   public static void main(String[] args) {
      (new Conductor()).go(args);
   }

   void initialize(String[] args) {
      PlanCommMgr pcm = new PlanCommMgr();
      Path.setPlanCommMgr(pcm);

      if (args.length > 0) {
         Interceptor.createAndStart(Integer.parseInt(args[0]));
      }
   }

   void go(String[] args) {
      initialize(args);

         System.out.println("Waiting for incoming connections");
//         while (true) {
//            try {
//               Thread.currentThread().sleep(10000);
//            } catch (InterruptedException e) {}
//         }
   }
}
