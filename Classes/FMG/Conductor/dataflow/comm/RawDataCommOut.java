package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.net.SocketControl;
import FMG.Conductor.dataflow.messages.*;

public class RawDataCommOut extends Thread {

   MessageSync sync;
   OutputStream os;

   InetAddress dest;
   int port;
   ConnID connID;

   public RawDataCommOut(OutputStream os, MessageSync sync) {
      this.os = os;
      this.sync = sync;
   }

   public RawDataCommOut(ConnID connID, InetAddress addr, int port) {
      this.connID = connID;
      this.dest = addr;
      this.port = port;
   }

   public void run() {
      try {
         if (os == null) {
            Socket s = new Socket(dest, port);
            os = s.getOutputStream();
            sync = Flow.findUpFlow(connID).getOut();

            (new RawDataCommIn(s.getInputStream(),
                             Flow.findDownFlow(connID).getIn())).start();
         }

         while (true) {
            try {
               Message m = sync.getMessage();

               if (m instanceof RawData) {
                  RawData rdm = (RawData) m;
                  rdm.writeRawBytes(os);
                  rdm.reclaimMessage();
               } else if (m instanceof DataFlowClose) {
                  ((DataFlowClose)m).reclaimMessage();
                  throw new EOFException();
               } else {
                  throw new RuntimeException("Attempt to write non-RawData " +
                                             "message to application");
               }
            } catch (InterruptedException e) { }
         }
      } catch (EOFException e) {
         try {
            SocketControl.shutdown(os);
         } catch (IOException e2) {}
         sync.close();
      } catch (IOException e) {
         System.err.println("Data connection failed: " + e);
         // TODO: what to do?  replan?  reconnect?
      } catch (MessageFlowClosed e) {
         System.err.println("message flow closed: " + e);
         // TODO: what to do?  replan?  reconnect?
      }
   }

}
