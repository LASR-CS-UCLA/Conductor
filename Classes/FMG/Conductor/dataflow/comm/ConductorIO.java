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

   NodeID nextNode;

   // Called when a SwitchPlan message requires a new ConductorIO be created
   public ConductorIO(SwitchPlan m) {
      activeStartupMessage = m;
      activeStartup = true;
      startOutputThread();
   }

   // Called by the ConductorServer when a new connection is received
   public ConductorIO(Socket s) {
      activeStartup = false;
      this.s = s;
      nextNode = new NodeID(s.getInetAddress());
      startInputThread();
   }

   public boolean verifyNextInPlan(SwitchPlan m) {
      PlanDistro plan = Path.findPath(m.connID).getPlan(m.version);
      int direction = (m.secondLeg ? Conductor.UP : Conductor.DOWN);

      return (plan.getNextNode(direction).equals(nextNode));
   }

   // Called in the input thread only in the case of a passive startup
   private void doPassiveStartup() {

      try {
         is = new DataFlowInputStream(s.getInputStream());
         os = new DataFlowOutputStream(s.getOutputStream());

      } catch (IOException e) {
         throw new RuntimeException("TODO: case not handled");
      }

      doPassiveHandshake();

      startOutputThread();
   }

   void doPassiveHandshake() {
      DataFlowMessage m;

      try {
         m = (DataFlowMessage) is.readMessage();
      } catch (IOException e) {
         throw new RuntimeException("TODO: case not handled");
      }

      /*
       * The first message is expected to be sent from the active startup
       * process.
       */
      if (! (m instanceof SwitchPlan)) {
         throw new RuntimeException("ConductorIO: got unexpected message: " 
                                                                       + m);
      }

System.out.println("ConductorIO: input got SwitchPlan message");

      // hook up to the appropriate flow
      Flow.createIfNeeded(((SwitchPlan)m).connID);
      int direction = (((SwitchPlan)m).secondLeg ? Conductor.UP : 
                                                   Conductor.DOWN);
      hookToFlow(direction, ((SwitchPlan)m).connID);

      try {
         nextGap.handleMessage(m);
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("TODO: case not handled");
      }
   }

   // This is the procedure run in the input thread
   public void handleInputStream() {
      DataFlowMessage m;

System.out.println("ConductorIO: Input Stream started (active = " + 
                   activeStartup + ")");

      // passive startup is done prior to input handling on both sides
      if (! activeStartup) {
         doPassiveStartup();
      } else {
         doPassiveHandshake();
      }

      try {
         while (true) {
            m = (DataFlowMessage) is.readMessage();

            if (m.reverse) {
               prevGap.handleReverseMessage(m);
            } else {
               nextGap.handleMessage(m);
            }
         }
      } catch (IOException e) {
         System.out.println("ConductorIO: closed (input)");
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("TODO: case not handled");
      }

   }

   // Called in the output thread only in the case of an active startup
   private void doActiveStartup() {
      try {
         PlanDistro plan = Path.findPath(activeStartupMessage.connID).
                                getPlan(activeStartupMessage.version);
         nextNode = plan.getNextNode(activeStartupMessage.secondLeg ?
                                     Conductor.UP : Conductor.DOWN);
         s = new Socket(nextNode.getAddress(), ConductorServer.CONDUCTOR_PORT);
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

   // This is the procedure run in the output thread
   public void handleOutputStream() {

      DataFlowMessage m;

System.out.println("ConductorIO: Output Stream started (active = " + 
                   activeStartup + ")");
      if (activeStartup) {
         doActiveStartup();
      }

      try {
         while (true) {
            m = getNextMessage();

            // on close, unhook from sending gap
            if (m instanceof DataFlowClose) {
               if (m.reverse) {
                  setNextGap(null);
               } else {
                  setPrevGap(null);
               }
            }

            os.writeMessage(m);
            m.recycle();
            m = null;
         }
      } catch (IOException e) {
         System.out.println("ConductorIO: closed (output)");
      } catch (MessageFlowClosed e) {
         System.out.println("ConductorIO: closing (from output end)");
         try {
            s.close();
         } catch (IOException ignore) {}
      }
   }

}
