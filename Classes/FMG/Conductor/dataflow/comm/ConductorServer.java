package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.util.Debug;
import FMG.Conductor.util.Measure;
import FMG.Conductor.dataflow.*;

public class ConductorServer extends Thread {
   public static final int CONDUCTOR_PORT = 
                             Conductor.getIntProperty("DataPort", 4446);

   public static void createAndStart() {
      (new ConductorServer()).start();
   }

   protected ConductorServer() {
      super();
      if (Debug.level > Debug.DEBUG_AID) {
         setName("ConductorServer");
      }
      setPriority(MIN_PRIORITY + 1);
   }

   public void run() {
      ServerSocket ss;
      try {
         ss = new ServerSocket(CONDUCTOR_PORT);
      } catch (IOException e) {
         throw new RuntimeException("Can't start data connection server");
      }

      while (true) {

         try {
            Socket s = ss.accept();

            if (Measure.on) {
               long acceptTime = Measure.getTime();
               Measure.println("ConductorServer received new connection " + 
                               acceptTime + " msec");
            }

            if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
               Debug.println("Got data connection from " + s.getInetAddress());
            }

            IOManager.handleIncoming(s);
         } catch (IOException e) {
             System.err.println("Exception accepting data connection: " + e);
         }
      }
   }
}
