package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;

public class PlanCommOut extends Thread {
   InetAddress addr;
   Socket s;
   PlanningOutputStream output;
   MessageSync mq;

   public PlanCommOut(MessageSync mq, InetAddress addr) {
      this.mq = mq;
      this.addr = addr;
   }

   public PlanCommOut(MessageSync mq, Socket s) {
      this.mq = mq;
      this.s = s;
   }

   public void run() {

      try {
         if (s == null) {
            s = new Socket(addr, PlanCommServer.PLAN_COMM_SERVER_PORT);
         }
         output = new PlanningOutputStream(s.getOutputStream());

System.out.println("About to startup PlanCommIn");
         (new PlanCommIn(s.getInputStream())).start();

         while (true) {
            try {
               PlanningMessage m = (PlanningMessage) mq.getMessage();
               output.writeMessage(m);
               m.reclaimMessage();
            } catch (InterruptedException e) {
               throw new RuntimeException("PlanCommOut does not handle " +
                                          "interruptions!");
            }
         }

      } catch (IOException e) {
         mq.close();
System.out.println("Comm out going away");
      } catch (MessageFlowClosed e) {
System.out.println("Comm out going away");
      }
   }
}
