package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.MessageQueue;

public class PlanCommOut extends Thread {
   InetAddress addr;
   Socket s;
   PlanningOutputStream output;
   MessageQueue mq;

   public PlanCommOut(MessageQueue mq, InetAddress addr) {
      this.mq = mq;
      this.addr = addr;
   }

   public PlanCommOut(MessageQueue mq, Socket s) {
      this.mq = mq;
      this.s = s;
   }

   public void run() {

      try {
         if (s == null) {
            s = new Socket(addr, PlanCommServer.PLAN_COMM_SERVER_PORT);
         }
         output = new PlanningOutputStream(s.getOutputStream());

         (new PlanCommIn(s.getInputStream())).start();

         while (true) {
            try {
               output.writeMessage(mq.dequeue());
            } catch (InterruptedException e) {}
         }

      } catch (IOException e) {
         mq.close();
System.out.println("Comm out going away");
      }
   }
}
