package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;
import java.util.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.planning.messages.PlanDistro;
import FMG.Conductor.planning.Path;

public class ConductorIO extends IO {

   protected Socket s;

   protected DataFlowInputStream is;
   protected DataFlowOutputStream os;

   protected boolean activeStartup;
   SwitchPlan activeStartupMessage;

   public ConductorIO(SwitchPlan m) {
      activeStartupMessage = m;
      activeStartup = true;
      startOutputThread();
   }

   public ConductorIO(Socket s) {
      activeStartup = false;
      this.s = s;
      startInputThread();
   }

   public void handleInputStream() {
      DataFlowMessage m;

System.out.println("ConductorIO: Input Stream started (active = " + 
                   activeStartup + ")");

      if (! activeStartup) {
         try {
            is = new DataFlowInputStream(s.getInputStream());
            os = new DataFlowOutputStream(s.getOutputStream());

            m = (DataFlowMessage) is.readMessage();
         } catch (IOException e) {
            throw new RuntimeException("TODO: case not handled");
         }

         if (! (m instanceof SwitchPlan)) {
            throw new RuntimeException("ConductorIO: got unexpected message: " 
                                                                          + m);
         }

System.out.println("ConductorIO: input got SwitchPlan message");

         // hook up
         Flow.findDownFlow(((SwitchPlan)m).connID).setInput(this);

         // TODO: get and implement plan

         try {
            nextGap.handleMessage(m);
         } catch (MessageFlowClosed e) {
            throw new RuntimeException("TODO: case not handled");
         }

         startOutputThread();
      }

      try {
         while (true) {
            m = (DataFlowMessage) is.readMessage();

            if (m instanceof SwitchPlan) {
System.out.println("ConductorIO: input got SwitchPlan message");
               Flow.findUpFlow(((SwitchPlan)m).connID).setInput(this);
            }

            if (m.reverse) {
               prevGap.handleReverseMessage(m);
            } else {
               nextGap.handleMessage(m);
            }
         }
      } catch (IOException e) {
         throw new RuntimeException("TODO: case not handled");
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("TODO: case not handled");
//    set one of the gaps to null?
      }

   }

   public void handleOutputStream() {

      DataFlowMessage m = null;
System.out.println("ConductorIO: Output Stream started (active = " + 
                   activeStartup + ")");
      if (activeStartup) {
         try {
            PlanDistro plan = Path.findPath(activeStartupMessage.connID).
                                   getPlan(activeStartupMessage.version);
            s = new Socket(plan.getNextNode(Conductor.DOWN).getAddress(),
                           ConductorServer.CONDUCTOR_PORT);
            plan.recycle();

            is = new DataFlowInputStream(s.getInputStream());
            os = new DataFlowOutputStream(s.getOutputStream());

            os.writeMessage(activeStartupMessage);
            activeStartupMessage.recycle();

            startInputThread();
         } catch (IOException e) {
            throw new RuntimeException("TODO: case not handled");
         }
      }

      try {
         while (true) {
            m = getNextMessage();
            os.writeMessage(m);
            m.recycle();
            m = null;
         }
      } catch (IOException e) {
         throw new RuntimeException("TODO: case not handled");
      }
   }

}
