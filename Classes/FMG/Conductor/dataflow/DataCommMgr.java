package FMG.Conductor.dataflow;

import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.comm.*;

public class DataCommMgr {
   public DataCommMgr() {
      (new DataCommServer(this)).start();
   }

   public void acceptRawIncoming(ConnID connID, Socket s) {
      (new RawDataCommIn(connID, s)).start();
   }

   public void acceptIncoming(Socket s) {
      (new DataCommIn(s)).start();
   }

   public void connectTo(ConnID connID, InetAddress addr) {
      (new DataCommOut(connID, addr)).start();
   }

   public void connectToRaw(ConnID connID, InetAddress addr, int port) {
      (new RawDataCommOut(connID, addr, port)).start();
   }
}
