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

   protected PlanCommOut(MessageSync mq, InetAddress addr) {
      this.mq = mq;
      this.addr = addr;
   }

   protected PlanCommOut(MessageSync mq, Socket s) {
      this.mq = mq;
      this.s = s;
   }

   public static void createAndStart(MessageSync mq, InetAddress addr) {
      PlanCommOut pco = new PlanCommOut(mq, addr);
//      pco.setPriority(NORM_PRIORITY + 1);
      pco.setPriority(MIN_PRIORITY + 1);
      pco.start();
   }

   public static void createAndStart(MessageSync mq, Socket s) {
      PlanCommOut pco = new PlanCommOut(mq, s);
//      pco.setPriority(NORM_PRIORITY + 1);
      pco.setPriority(MIN_PRIORITY + 1);
      pco.start();
   }

   public void run() {

      try {
         if (s == null) {
            s = new Socket(addr, PlanCommServer.PLAN_COMM_SERVER_PORT);
         }
         output = new PlanningOutputStream(s.getOutputStream());

System.out.println("About to startup PlanCommIn");
         PlanCommIn.createAndStart(s.getInputStream());

         while (true) {
            try {
               PlanningMessage m = (PlanningMessage) mq.getMessage();
               output.writeMessage(m);
               m.recycle();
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
