package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;
import java.util.Vector;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

public class DataConnectionMaker extends Thread {
   protected static Vector makers = new Vector();

   protected InetAddress dest;
   protected int port;
   protected ConnID connID = new ConnID();
   protected boolean raw;

   protected DataConnectionMaker() {
      super();
   }

   protected static synchronized DataConnectionMaker getAvailableMaker() {
      DataConnectionMaker dcm;

      int num = makers.size();
      for (int i=0; i<num; i++) {
         dcm = (DataConnectionMaker) makers.elementAt(i);
         if (!dcm.isAlive()) {
            return dcm;
         }
      }

      dcm = new DataConnectionMaker();
      makers.addElement(dcm);
      return dcm;
   }

   public static void connectToNext(ConnID connID, InetAddress addr) {
      DataConnectionMaker dcm = getAvailableMaker();

System.out.println("creating data connection to " + addr);
      dcm.connID.copy(connID);
      dcm.dest = addr;
      dcm.port = DataConnectionAcceptor.DATA_CONNECTION_PORT;
      dcm.raw = false;
      dcm.start();
   }

   public static void connectToRaw(ConnID connID, InetAddress addr, 
                                        int port) {
      DataConnectionMaker dcm = getAvailableMaker();
System.out.println("creating raw data connection to port " + port);

      dcm.connID.copy(connID);
      dcm.dest = addr;
      dcm.port = port;
      dcm.raw = true;
      dcm.start();
   }

   public void run() {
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
   }

}
