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

   protected RawDataCommOut(OutputStream os, MessageSync sync) {
      this.os = os;
      this.sync = sync;
   }

   protected RawDataCommOut(ConnID connID, InetAddress addr, int port) {
      this.connID = connID;
      this.dest = addr;
      this.port = port;
   }

   public static void createAndStart(OutputStream os, MessageSync sync) {
      RawDataCommOut rdco = new RawDataCommOut(os, sync);
      rdco.setPriority(NORM_PRIORITY + 1);
      rdco.start();
   }

   public static void createAndStart(ConnID connID, InetAddress addr, 
                                                              int port) {
      RawDataCommOut rdco = new RawDataCommOut(connID, addr, port);
      rdco.setPriority(NORM_PRIORITY + 1);
      rdco.start();
   }

   public void run() {
System.out.println("RawDataCommOut started");
      try {
         if (os == null) {
            Socket s = new Socket(dest, port);
            os = s.getOutputStream();
            sync = Flow.findUpFlow(connID).getOut();

System.out.println("Trying to start RawDataCommIn");
            RawDataCommIn.createAndStart(s.getInputStream(),
                                         Flow.findDownFlow(connID).getIn());
         }

         while (true) {
            try {
               Message m = sync.getMessage();

               if (m instanceof RawData) {
                  RawData rdm = (RawData) m;
                  rdm.writeRawBytes(os);
os.flush();
                  rdm.recycle();
//System.out.print(")");
yield();
               } else if (m instanceof DataFlowClose) {
                  m.recycle();
                  throw new EOFException();
               } else {
                  throw new RuntimeException("Attempt to write non-RawData " +
                                             "message to application");
               }
            } catch (InterruptedException e) { }
         }
      } catch (EOFException e) {
         try {
System.out.println("RawDataCommOut closed");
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
