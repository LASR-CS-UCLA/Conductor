package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class DataConnectionAcceptor extends Thread {
   public static final int DATA_CONNECTION_PORT = 4446;

   public static void createAndStart() {
      (new DataConnectionAcceptor()).start();
   }

   protected DataConnectionAcceptor() {
      super();
   }

   public void run() {
      ServerSocket ss;
      try {
         ss = new ServerSocket(DATA_CONNECTION_PORT);
      } catch (IOException e) {
         throw new RuntimeException("Can't start data connection server");
      }

      while (true) {

         try {
            Socket s = ss.accept();
            Conductor.debug(2,"Got data connection from " + s.getInetAddress());

            DataFlowInputStream is = new DataFlowInputStream(
                                                   s.getInputStream());
            DataFlowOutputStream os = new DataFlowOutputStream(
                                                   s.getOutputStream());

            Message m = is.readMessage();

            if (m instanceof DataFlowInit) {
               ConnID connID = ((DataFlowInit) m).connID;

               Conductor.debug(2,"Got init for flow " + connID);

               Flow.findDownFlow(connID).setOutput(os);
               Flow.findUpFlow(connID).setInput(is);
            } else {
               throw new RuntimeException("DataConnectionAcceptor received " + 
                                          "bad init message type: " + m);
            }
         } catch (IOException e) {
             System.err.println("Exception accepting data connection: " + e);
         }
      }
   }
}
