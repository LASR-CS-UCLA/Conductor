package FMG.Conductor.dataflow.comm;

import java.net.*;
import java.io.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.planning.messages.PlanDistro;
import FMG.Conductor.planning.*;

public class RawIO extends IO {

   protected Socket s;
   protected InetAddress addr;
   protected int port;

   protected RawDataInputStream is;
   protected RawDataOutputStream os;

   public RawIO(Socket s, ConnID connID) {
      this.s = s;

      try {
         os = new RawDataOutputStream(s.getOutputStream());
      } catch (IOException e) {
         throw new RuntimeException("TODO: Case not handled");
      }

      // hook up to input end of flow
      Flow.createIfNeeded(connID);
      hookToFlow(Conductor.UP, connID);

      // wait for SwitchPlan
      startOutputThread();
   }

   public RawIO(InetAddress addr, int port) {
      this.port = port;
      this.addr = addr;

      // wait for SwitchPlan
      startOutputThread();
   }

   public boolean verifyNextInPlan(SwitchPlan m) {
      PlanDistro plan = Path.findPath(m.connID).getPlan(m.version);
      int direction = (m.secondLeg ? Conductor.UP : Conductor.DOWN);
      return (plan.getNextNode(direction) == null);
   }

   public void handlePlan(SwitchPlan m) {

      if (nextGap == null) {
         Flow.createIfNeeded(m.connID);
         hookToFlow(Conductor.DOWN, m.connID);
      }

      try {
         nextGap.handleMessage(m);
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("TODO: Case not handled");
      }

      if (is == null) {
         try {
            is = new RawDataInputStream(s.getInputStream());
         } catch (IOException e) {
            throw new RuntimeException("TODO: Case not handled");
         }

         startInputThread();
      }
   }

   public void handleInputStream() {
      DataFlowMessage m;
      try {
         while (true) {
            m = (DataFlowMessage) is.readMessage();
            if (m.reverse) {
               prevGap.handleReverseMessage(m);  // TODO: can this happen?
            } else {
               nextGap.handleMessage(m);
            }

            if (m instanceof DataFlowClose) {
               System.out.println("RawIO: input ended");
               return;
            }
         }
      } catch (IOException e) {
         throw new RuntimeException("TODO: Case not handled");
      } catch (MessageFlowClosed e) {
         is.shutdown();
         System.out.println("RawIO: input closed (MessageFlowClosed)");
      }

   }

   public void handleOutputStream() {
      if (s == null) {
         try {
            s = new Socket(addr, port);
            os = new RawDataOutputStream(s.getOutputStream());
         } catch (IOException e) {
            throw new RuntimeException("TODO: Case not handled");
         }
      }

      Message m = null;

      try {
         while (true) {
            m = getNextMessage();
            try {
               if (m instanceof SwitchPlan) {
                  if ( ! ( ((SwitchPlan) m).secondLeg)) {
                     // If this is the first leg, turn it around
                     ((SwitchPlan) m).secondLeg=true;
                     try {
                        m.retain();  // keep message from being recycled
                        nextGap.handleMessage((SwitchPlan) m);
                     } catch (MessageFlowClosed e) {
                        is.shutdown();
                     }

                     // now start up input
                     if (is == null) {
                        try {
                           is = new RawDataInputStream(s.getInputStream());
                        } catch (IOException e) {
                           throw new RuntimeException("TODO: Case not handled");
                        }

                        startInputThread();
                     }
                  }
                  // otherwise, just drop the message
               } else if (((DataFlowMessage) m).reverse) {
                  if (m instanceof DataFlowClose) {
                     is.shutdown();
                     System.out.println("RawIO: input closed (reverse)");
                  }
               } else {
                  os.writeMessage(m);

                  if (m instanceof DataFlowClose) {
                     System.out.println("RawIO: output closed");
                     return;
                  }
               }
            } finally {
               m.recycle();  // recycle any message we were handling
            }
         } // end of while loop
      } catch (IOException e) {
         prevGap.handleReverseMessage(DataFlowClose.getNewMessage(true));
         System.out.println("RawIO: IOException in output: " + e);
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("TODO: case not handled");
      }
   }

}
