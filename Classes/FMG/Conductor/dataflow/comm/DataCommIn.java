package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.dataflow.*;

public class DataCommIn extends Thread {

   MessageSync sync;
   DataFlowInputStream is;
   Socket s;

   public DataCommIn(InputStream is, MessageSync sync) {
      this.is = new DataFlowInputStream(is);
      this.sync = sync;
   }

   public DataCommIn(Socket s) {
      this.s = s;
   }

   public void run() {
      try {
         if (is == null) {
            is = new DataFlowInputStream(s.getInputStream());
            DataFlowMessage m = (DataFlowMessage) is.readMessage();

            if (m instanceof DataFlowInit) {
               ConnID connID = ((DataFlowInit) m).connID;

               Flow up = Flow.findUpFlow(connID);
               Flow down = Flow.findDownFlow(connID);

               if ((up == null) || (down == null)) {
                  throw new RuntimeException("Got connection for unknown " +
                                             "flow.");
               }

               sync = up.getIn();
               (new DataCommOut(s.getOutputStream(), down.getOut())).start();
            } else {
               throw new RuntimeException("Wrong message type at start " +
                                          "of data connection." + 
                                          m.getClass().getName());
            }
         }

         while (true) {
            sync.putMessage(is.readMessage());
         }
      } catch (MessageFlowClosed e) {
         System.out.println("Flow ended" + e);
         // TODO: what to do?
      } catch (IOException e) {
         System.out.println("Flow failed" + e);
         // TODO: what to do?
      }
   }

}
