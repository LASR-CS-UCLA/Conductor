package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class RawDataCommIn extends Thread {

   MessageSync sync;
   InputStream is;
   Socket s;
   ConnID connID;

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
            Flow up = new Flow(connID, true);
            Flow down = new Flow(connID, false);
            up.start();
            down.start();

            is = new DataInputStream(s.getInputStream());
            sync = up.getIn();

            (new RawDataCommOut(s.getOutputStream(), down.getOut())).start();
         }

         while (true) {
            sync.putMessage(new RawData(is));
         }
      } catch (IOException e) {
         System.err.println("Raw flow input failed: " + e);
         // TODO: what now?
      } catch (MessageFlowClosed e) {
         System.err.println("Raw flow input closed: " + e);
         // TODO: what now?
      }
   }

}
