package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.MessageSync;
import FMG.Conductor.planning.messages.PlanningMessageFactory;

public class PlanCommOut extends Thread {
   InetAddress addr;
   Socket s;
   DataOutputStream output;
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
         output = new DataOutputStream(s.getOutputStream());

         (new PlanCommIn(s.getInputStream())).start();

         while (true) {
            try {
               PlanningMessageFactory.writeMessage(output, mq.getMessage());
            } catch (InterruptedException e) {
               System.out.println("PlanCommOut does not handle interruptions!");
               System.exit(1);
            }
         }

      } catch (IOException e) {
         mq.close();
System.out.println("Comm out going away");
      }
   }
}
