package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.net.SocketControl;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class RawDataCommIn extends Thread {

   MessageSync sync;
   InputStream is;
   Socket s;
   ConnID connID;

   protected RawDataCommIn(InputStream is, MessageSync sync) {
      this.is = is;
      this.sync = sync;
   }

   protected RawDataCommIn(ConnID connID, Socket s) {
      this.connID = connID;
      this.s = s;
   }

   public static void createAndStart(InputStream is, MessageSync sync) {
      RawDataCommIn rdci = new RawDataCommIn(is, sync);
      rdci.setPriority(NORM_PRIORITY - 1);
      rdci.start();
   }

   public static void createAndStart(ConnID connID, Socket s) {
      RawDataCommIn rdci = new RawDataCommIn(connID, s);
      rdci.setPriority(NORM_PRIORITY - 1);
      rdci.start();
   }

   public void run() {
System.out.println("RawDataCommIn started");
      try {
         if (is == null) {
            Flow up = Flow.findUpFlow(connID);
            Flow down = Flow.findDownFlow(connID);

            is = new DataInputStream(s.getInputStream());
            sync = up.getIn();

            RawDataCommOut.createAndStart(s.getOutputStream(), down.getOut());
         }

         while (true) {
            RawData msg = RawData.getNewMessage();
            msg.readRawBytes(is);
            sync.putMessage(msg);
//System.out.print("(");
yield();
         }
      } catch (EOFException e) {
         try {
            sync.putMessage(DataFlowClose.getNewMessage());
         } catch (MessageFlowClosed e2) {
         // TODO: what now?
         }
         sync.close();
         try {
            SocketControl.shutdown(is);
         } catch (IOException e2) {}
         System.out.println("Raw input stream closed");
      } catch (IOException e) {
         System.err.println("Raw flow input failed: " + e);
         // TODO: what now?
      } catch (MessageFlowClosed e) {
         System.err.println("Raw flow input closed: " + e);
         // TODO: what now?
      }
   }

}
