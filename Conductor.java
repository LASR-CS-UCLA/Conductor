import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.dataflow.comm.*;

public class Conductor {
   public static void main(String[] args) {
      (new Conductor()).go(args);
   }

   void initialize(String[] args) {
      PlanCommMgr pcm = new PlanCommMgr();
      Path.setPlanCommMgr(pcm);

      DataConnectionAcceptor.createAndStart();
      if (args.length > 0) {
         Interceptor.createAndStart(Integer.parseInt(args[0]));
      }
   }

   void go(String[] args) {
      initialize(args);

      System.out.println("Waiting for incoming connections");
   }
}
