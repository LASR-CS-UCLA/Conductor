package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class DataConnectionMaker implements Runnable {
   protected InetAddress dest;
   protected int port;
   protected ConnID connID = new ConnID();
   protected boolean raw;

   public static void connectToNext(ConnID connID, InetAddress addr) {
      DataConnectionMaker dcm = new DataConnectionMaker();

System.out.println("creating data connection to " + addr);
      dcm.connID.copy(connID);
      dcm.dest = addr;
      dcm.port = DataConnectionAcceptor.DATA_CONNECTION_PORT;
      dcm.raw = false;
      ThreadRecycler.startNewJob(dcm);
   }

   public static void connectToRaw(ConnID connID, InetAddress addr, 
                                        int port) {
      DataConnectionMaker dcm = new DataConnectionMaker();
System.out.println("creating raw data connection to port " + port);

      dcm.connID.copy(connID);
      dcm.dest = addr;
      dcm.port = port;
      dcm.raw = true;
      ThreadRecycler.startNewJob(dcm);
   }

   public void run() {
System.out.println("DataConnectionMaker starting");
      try {
         Socket s = new Socket(dest, port);

         MessageInputStream is;
         MessageOutputStream os;
         if (raw) {
            is = new RawDataInputStream(s.getInputStream());
            os = new RawDataOutputStream(s.getOutputStream());
         } else {
            is = new DataFlowInputStream(s.getInputStream());
            os = new DataFlowOutputStream(s.getOutputStream());
            os.writeMessage(DataFlowInit.getNewMessage(connID));
         }

         Flow.findUpFlow(connID).setOutput(os);
         Flow.findDownFlow(connID).setInput(is);
      } catch (IOException e) {
         System.out.println("Error forming connection: " + e);
      }
System.out.println("DataConnectionMaker done");
   }

}
