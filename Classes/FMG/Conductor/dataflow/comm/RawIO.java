package FMG.Conductor.dataflow.comm;

import java.net.*;
import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class RawIO extends IO {

   protected Socket s;
   protected InetAddress addr;
   protected int port;

   protected RawDataInputStream is;
   protected RawDataOutputStream os;

   public RawIO(Socket s) {
      this.s = s;

      try {
         os = new RawDataOutputStream(s.getOutputStream());
      } catch (IOException e) {
         throw new RuntimeException("TODO: Case not handled");
      }

      startOutputThread();
   }

   public RawIO(InetAddress addr, int port) {
      this.port = port;
      this.addr = addr;

      startOutputThread();
   }

   public void handlePlan(SwitchPlan m) {

      // TODO: get plan and implement it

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
               prevGap.handleReverseMessage(m);
            } else {
               nextGap.handleMessage(m);
            }
         }
      } catch (IOException e) {
         throw new RuntimeException("TODO: Case not handled");
      } catch (MessageFlowClosed e) {
         is.shutdown();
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
            if (m instanceof SwitchPlan) {
               if ( ! ( ((SwitchPlan) m).secondLeg)) {
                  // If this is the first leg, turn it around
                  ((SwitchPlan) m).secondLeg=true;
                  try {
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
               } else {
                  // If this is the second leg, throw it away
                  m.recycle();
               }
            } else {
               os.writeMessage(m);
               m.recycle();
            }
            m = null;
         }
      } catch (IOException e) {
         prevGap.handleReverseMessage(DataFlowClose.getNewMessage(true));
         if (m!=null) {
            m.recycle();
         }
      }
   }

}
