package FMG.Conductor.dataflow;

import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.comm.*;

public class DataCommMgr {

   protected static DataCommMgr dcm;

   protected DataCommMgr() {
      DataCommServer.createAndStart(this);
   }

   public static DataCommMgr getDataCommMgr() {
      if (dcm == null) {
         dcm = new DataCommMgr();
      }

      return dcm;
   }

   public void acceptRawIncoming(ConnID connID, Socket s) {
      RawDataCommIn.createAndStart(connID, s);
   }

   public void acceptIncoming(Socket s) {
      DataCommIn.createAndStart(s);
   }

   public void connectTo(ConnID connID, NodeID addr) {
      DataCommOut.createAndStart(connID, addr.getAddress());
   }

   public void connectToRaw(ConnID connID, NodeID addr, int port) {
      RawDataCommOut.createAndStart(connID, addr.getAddress(), port);
   }
}
