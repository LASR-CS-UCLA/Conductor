package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.Conductor;

public class ConductorServer extends Thread {
   public static final int CONDUCTOR_PORT = 4446;

   public static void createAndStart() {
      (new ConductorServer()).start();
   }

   protected ConductorServer() {
      super();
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
            Conductor.debug(2,"Got data connection from " + s.getInetAddress());

            new ConductorIO(s);
         } catch (IOException e) {
             System.err.println("Exception accepting data connection: " + e);
         }
      }
   }
}
