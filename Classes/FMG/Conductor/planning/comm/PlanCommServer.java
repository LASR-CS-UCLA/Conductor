package FMG.Conductor.planning.comm;

import java.net.Socket;
import java.net.ServerSocket;
import java.io.IOException;

import FMG.Conductor.Conductor;
import FMG.Conductor.planning.*;
import FMG.Conductor.util.Debug;

public class PlanCommServer extends Thread {

   final static int PLAN_COMM_SERVER_PORT = 
                             Conductor.getIntProperty("PlanningPort", 4445);

   ServerSocket s;
   PlanCommMgr commMgr;

   protected PlanCommServer(PlanCommMgr pcm) {
      if (Debug.level > Debug.DEBUG_AID) {
         setName("PlanCommServer");
      }

      commMgr = pcm;
      try {
         s = new ServerSocket(PLAN_COMM_SERVER_PORT);
      } catch (IOException e) {
         throw new RuntimeException("Could not bind to plan comm port: " + e);
      }
   }

   public static void createAndStart(PlanCommMgr pcm) {
      PlanCommServer pcs = new PlanCommServer(pcm);
      pcs.setPriority(MIN_PRIORITY+1);
      pcs.start();
   }

   public void run () {
      while (true) {
         try {
            commMgr.acceptIncoming(s.accept());
         } catch (IOException e) {
            System.err.println("Error accepting connection to plann comm port "
                               + e);
         }
      }
   }
}
