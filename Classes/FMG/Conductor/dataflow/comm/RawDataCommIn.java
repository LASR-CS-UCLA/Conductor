package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.net.SocketControl;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class RawDataCommIn extends Thread {

   private final int BUF_SIZE = 1024;

   MessageSync sync;
   InputStream is;
   Socket s;
   ConnID connID;
   byte[] buf = new byte[BUF_SIZE];

   public RawDataCommIn(InputStream is, MessageSync sync) {
      this.is = is;
      this.sync = sync;
   }

   public RawDataCommIn(ConnID connID, Socket s) {
      this.connID = connID;
      this.s = s;
   }

   public void run() {
      try {
         if (is == null) {
            Flow up = Flow.findUpFlow(connID);
            Flow down = Flow.findDownFlow(connID);

            is = new DataInputStream(s.getInputStream());
            sync = up.getIn();

            (new RawDataCommOut(s.getOutputStream(), down.getOut())).start();
         }

         while (true) {
            int len = is.read(buf, 0, BUF_SIZE);
            if (len<0) {
               throw new EOFException();
            }
            sync.putMessage(new RawData(buf, 0, len));
         }
      } catch (EOFException e) {
         try {
            sync.putMessage(new DataFlowClose());
         } catch (MessageFlowClosed e2) {
         // TODO: what now?
         }
         sync.close();
         try {
            SocketControl.shutdown(is);
         } catch (IOException e2) {}
         System.out.println("Raw stream closed");
      } catch (IOException e) {
         System.err.println("Raw flow input failed: " + e);
         // TODO: what now?
      } catch (MessageFlowClosed e) {
         System.err.println("Raw flow input closed: " + e);
         // TODO: what now?
      }
   }

}
