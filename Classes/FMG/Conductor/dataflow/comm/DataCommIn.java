package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.dataflow.*;

public class DataCommIn extends Thread {

   MessageSync sync;
   DataInputStream is;
   Socket s;
   DataFlowMessageFactory factory = DataFlowMessageFactory.getFactory();

   public DataCommIn(DataInputStream is, MessageSync sync) {
      this.is = is;
      this.sync = sync;
   }

   public DataCommIn(Socket s) {
      this.s = s;
   }

   public void run() {
      try {
         if (is == null) {
            is = new DataInputStream(s.getInputStream());
            DataOutputStream os = new DataOutputStream(s.getOutputStream());
            DataFlowMessage m = (DataFlowMessage) factory.readMessage(is);

            if (m instanceof DataFlowInit) {
               ConnID connID = ((DataFlowInit) m).connID;

               Flow up = Flow.findUpFlow(connID);
               Flow down = Flow.findDownFlow(connID);

               if ((up == null) || (down == null)) {
                  throw new RuntimeException("Got connection for unknown " +
                                             "flow.");
               }

               sync = up.getIn();
               (new DataCommOut(os, down.getOut())).start();
            } else {
               throw new RuntimeException("Wrong message type at start " +
                                          "of data connection." + 
                                          m.getClass().getName());
            }
         }

         while (true) {
            sync.putMessage(factory.readMessage(is));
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
