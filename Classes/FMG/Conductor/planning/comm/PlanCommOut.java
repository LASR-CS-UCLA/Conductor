package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;

public class PlanCommOut extends Job {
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
      ThreadRecycler.startNewJob(new PlanCommOut(mq, addr), 
                                 Thread.MIN_PRIORITY + 1);
   }

   public static void createAndStart(MessageSync mq, Socket s) {
      ThreadRecycler.startNewJob(new PlanCommOut(mq, s), 
                                 Thread.MIN_PRIORITY + 1);
   }

   public void run() {

      try {
         if (s == null) {
            s = new Socket(addr, PlanCommServer.PLAN_COMM_SERVER_PORT);
         }
         output = new PlanningOutputStream(s.getOutputStream());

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
         if (Debug.level > Debug.PATH_CLOSED) {
            Debug.println("PlanCommOut going away");
         }
      } catch (MessageFlowClosed e) {
         if (Debug.level > Debug.PATH_CLOSED) {
            Debug.println("PlanCommOut going away");
         }
      }
   }
}
