package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;
import FMG.Conductor.planning.*;

public class PlanComm extends Job {

   InetAddress addr;
   Socket s;
   PlanningOutputStream output;
   PlanCommMgr commMgr;

   public PlanComm(InetAddress addr, PlanCommMgr commMgr) throws IOException {
      this.addr = addr;
      this.commMgr = commMgr;
      s = new Socket(addr, PlanCommServer.PLAN_COMM_SERVER_PORT);

      output = new PlanningOutputStream(s.getOutputStream());

      /* start input job */
      ThreadRecycler.startNewJob(this, Thread.MIN_PRIORITY + 1);
   }

   public PlanComm(Socket s, PlanCommMgr commMgr) throws IOException {
      this.s = s;
      this.commMgr = commMgr;
      addr = s.getInetAddress();

      output = new PlanningOutputStream(s.getOutputStream());

      /* start input job */
      ThreadRecycler.startNewJob(this, Thread.MIN_PRIORITY + 1);
   }

   public static void registerMessages() {
      PlanPathInit.registerSelf();
      PlanDistro.registerSelf();
      PlanningInfo.registerSelf();
      PlanningDone.registerSelf();
      TriggerPlanning.registerSelf();
      PathClose.registerSelf();
   }

   // main code for input thread
   protected void handleInput() {
      PlanningInputStream input;

      try {
         input = new PlanningInputStream(s.getInputStream());

         while (true) {
            PlanningMessage m = (PlanningMessage) input.readMessage();
            if (Debug.level > Debug.PATH_DATA) {
               Debug.println("## Got: " + m);
            }
            Path.findPath(m.connID).handleMessage(m);
         }
      } catch (IOException e) {
         if (Debug.level > Debug.PATH_OPEN_CLOSE) {
            Debug.println("PlanComm: input stream from " + addr + " failed");
         }
         // remove self from eligible list
         commMgr.removeCommObj(new NodeID(addr));
         try {
            s.close();
         } catch (IOException ignore) {}
      }
   }

   public void sendMessage(PlanningMessage m) throws IOException {
      if (Debug.level > Debug.PATH_DATA) {
         Debug.println("## Sending: " + m);
      }
      output.writeMessage(m);
      m.recycle();
   }

   public void run() {
      if (Debug.level > Debug.DEBUG_AID) {
         currentThread.setName("PlanComm(" + addr.getHostAddress() + ")");
      }
      handleInput();
   }
}
