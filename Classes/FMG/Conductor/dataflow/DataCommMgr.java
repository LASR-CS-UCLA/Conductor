package FMG.Conductor.dataflow;

import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.comm.*;

public class DataCommMgr {

   protected static DataCommMgr dcm;

   protected DataCommMgr() {
      (new DataCommServer(this)).start();
   }

   public static DataCommMgr getDataCommMgr() {
      if (dcm == null) {
         dcm = new DataCommMgr();
      }

      return dcm;
   }

   public void acceptRawIncoming(ConnID connID, Socket s) {
      (new RawDataCommIn(connID, s)).start();
   }

   public void acceptIncoming(Socket s) {
      (new DataCommIn(s)).start();
   }

   public void connectTo(ConnID connID, NodeID addr) {
      (new DataCommOut(connID, addr.getAddress())).start();
   }

   public void connectToRaw(ConnID connID, NodeID addr, int port) {
      (new RawDataCommOut(connID, addr.getAddress(), port)).start();
   }
}
