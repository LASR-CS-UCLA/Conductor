package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class DataCommOut extends Thread {

   MessageSync sync;
   DataOutputStream os;

   InetAddress dest;
   ConnID connID;

   DataFlowMessageFactory factory = DataFlowMessageFactory.getFactory();

   public DataCommOut(DataOutputStream os, MessageSync sync) {
      this.os = os;
      this.sync = sync;
   }

   public DataCommOut(ConnID connID, InetAddress addr) {
      this.connID = connID;
      this.dest = addr;
   }

   public void run() {
      try {
         if (os == null) {
            Socket s = new Socket(dest, DataCommServer.DATA_COMM_SERVER_PORT);
            os = new DataOutputStream(s.getOutputStream());
            sync = Flow.findUpFlow(connID).getOut();

            DataInputStream is = new DataInputStream(s.getInputStream());
            (new DataCommIn(is,Flow.findDownFlow(connID).getIn())).start();

            factory.writeMessage(os, new DataFlowInit(connID));
         }

         while (true) {
            try {
               factory.writeMessage(os, sync.getMessage());
            } catch (InterruptedException e) {}
         }
      } catch (IOException e) {
         System.err.println("Data connection failed: " + e);
         // TODO: what to do?  replan?  reconnect?
      } catch (MessageFlowClosed e) {
         System.err.println("Data connection failed: " + e);
      }
   }

}
