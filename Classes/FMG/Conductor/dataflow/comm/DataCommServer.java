package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.dataflow.*;

public class DataCommServer extends Thread {

   final static int DATA_COMM_SERVER_PORT=4446;

   ServerSocket ss;
   DataCommMgr dcm;

   protected DataCommServer(DataCommMgr dcm) {
      try {
         ss = new ServerSocket(DATA_COMM_SERVER_PORT);
         this.dcm = dcm;
      } catch (IOException e) {
         throw new RuntimeException("Could not bind to data comm port " + e);
      }
   }

   public static void createAndStart(DataCommMgr dcm) {
      DataCommServer dcs = new DataCommServer(dcm);
      dcs.setPriority(MIN_PRIORITY);
      dcs.start();
   }

   public void run() {
      while (true) {
         try {
            Socket s = ss.accept();
System.out.println("Got a new data connection");
            dcm.acceptIncoming(s);
         } catch (IOException e) {
            System.err.println("Error accepting connection to data comm port "
                               + e);
         }
      }
   }
}
