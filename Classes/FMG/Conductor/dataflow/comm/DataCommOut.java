package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class DataCommOut extends Thread {

   MessageSync sync;
   DataFlowOutputStream os;

   InetAddress dest;
   ConnID connID;

   protected DataCommOut(OutputStream os, MessageSync sync) {
      this.os = new DataFlowOutputStream(os);
      this.sync = sync;
   }

   protected DataCommOut(ConnID connID, InetAddress addr) {
      this.connID = connID;
      this.dest = addr;
   }

   public static void createAndStart(OutputStream os, MessageSync sync) {
      DataCommOut dco = new DataCommOut(os, sync);
      dco.setPriority(NORM_PRIORITY + 1);
      dco.start();
   }

   public static void createAndStart(ConnID connID, InetAddress addr) {
      DataCommOut dco = new DataCommOut(connID, addr);
      dco.setPriority(NORM_PRIORITY + 1);
      dco.start();
   }

   public void run() {
      Message m;

System.out.println("DataCommOut started");
      try {
         if (os == null) {
            Socket s = new Socket(dest, DataCommServer.DATA_COMM_SERVER_PORT);
            os = new DataFlowOutputStream(s.getOutputStream());
            sync = Flow.findUpFlow(connID).getOut();

            DataCommIn.createAndStart(s.getInputStream(),
                                      Flow.findDownFlow(connID).getIn());

            m = DataFlowInit.getNewMessage(connID);
            os.writeMessage(m);
            m.recycle();
         }

         while (true) {
            try {
               m = sync.getMessage();
               os.writeMessage(m);
               m.recycle();
//System.out.print(">");
yield();
            } catch (InterruptedException e) {}
         }
      } catch (IOException e) {
         System.err.println("Data connection failed: " + e);
         // TODO: what to do?  replan?  reconnect?
      } catch (MessageFlowClosed e) {
         System.err.println("DataCommOut: closing");
         os.shutdown();
      }
   }

}
