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

   protected DataCommIn(InputStream is, MessageSync sync) {
      this.is = new DataFlowInputStream(is);
      this.sync = sync;
   }

   protected DataCommIn(Socket s) {
      this.s = s;
   }

   public static void createAndStart(InputStream is, MessageSync sync) {
      DataCommIn dci = new DataCommIn(is, sync);
      dci.setPriority(NORM_PRIORITY - 1);
      dci.start();
   }

   public static void createAndStart(Socket s) {
      DataCommIn dci = new DataCommIn(s);
      dci.setPriority(NORM_PRIORITY - 1);
      dci.start();
   }

   public void run() {
System.out.println("DataCommIn started");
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
               DataCommOut.createAndStart(s.getOutputStream(), down.getOut());
            } else {
               throw new RuntimeException("Wrong message type at start " +
                                          "of data connection." + 
                                          m.getClass().getName());
            }
         }

         while (true) {
            sync.putMessage(is.readMessage());
//System.out.print("<");
yield();
         }
      } catch (MessageFlowClosed e) {
         System.out.println("Flow ended: " + e);
         is.shutdown();
      } catch (EOFException e) {
         System.out.println("DataCommIn: got EOF");
      } catch (IOException e) {
         System.out.println("Flow failed: " + e);
         // TODO: what to do?
      }
   }

}
