package FMG.Conductor.dataflow.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.net.SocketOps;
import FMG.IPcept.SocketControl;
import FMG.Conductor.util.*;

public class FastPathIO extends Job {

   protected InputStream is;
   protected OutputStream os;
   protected String dir;

   protected static final int BUFFER_SIZE = 10240;

   public static void createDatapath(Socket clientSocket,
                                     InetAddress sourceAddr, int sourcePort,
                                     InetAddress destAddr, int destPort) {
      if (Debug.on) {
         Debug.println(Debug.DATAFLOW_OPEN_CLOSE, 
                       "FastpathIO: Bypassing conductor.");
         Debug.println(Debug.DATAFLOW_OPEN_CLOSE,
                       "Attempting to masquerade as " + sourceAddr);

      }

      Socket serverSocket;
      try {
         serverSocket = 
               SocketControl.createUnproxiedSocket(destAddr, destPort, 
                                                   sourceAddr, sourcePort);
      } catch (IOException e) {
         // Fall back on normal method
         if (Debug.on) {
            Debug.println(Debug.WARNING,
                          "Warning: Failed to masquerade as source");
            Debug.println(Debug.DATAFLOW_OPEN_CLOSE, "Error was: " + e);
         }
         try {
            serverSocket = new Socket(destAddr, destPort);
         } catch (IOException e2) {
            if (Debug.on) {
               Debug.println(Debug.WARNING,
                             "FastPathIO: Connection failed.");
            }
            try {
               clientSocket.close();
            } catch (IOException ignore) {}
            return;
         }
      }

      createAndStart(clientSocket, serverSocket, "upstream");
      createAndStart(serverSocket, clientSocket, "downstream");
     
   }

   protected static void createAndStart(Socket inSock, Socket outSock, 
                                                           String dir) {
      FastPathIO fp = new FastPathIO(inSock, outSock, dir);
      ThreadRecycler.startNewJob(fp, Thread.MAX_PRIORITY);
   }

   protected FastPathIO(Socket inSock, Socket outSock, String dir) {
      try {
         is = inSock.getInputStream();
         os = outSock.getOutputStream();
         this.dir = dir;
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }


   public void run() {
      byte[] buffer = new byte[BUFFER_SIZE];
      int len;

      if (Debug.on && (Debug.level > Debug.DEBUG_AID)) {
         currentThread.setName("FastPathIO(" + dir + ")");
      }

      while (true) {
         try {
            len = is.read(buffer);
         } catch (IOException e) {
            // couldn't read ... do a half close on output stream
            shutdown(os);
            return;
         }

         if (len == -1) {
            shutdown(os);
            return;
         }

         try {
             os.write(buffer, 0, len);
             os.flush();
         } catch (IOException e) {
            // couldn't write ... do a half close on input stream
            shutdown(os);
            return;
         }
      }
   }

   protected void shutdown(InputStream is) {
      try {
         SocketOps.shutdown(is);
      } catch (IOException e) {
         if (Debug.on) {
            Debug.println(Debug.WARNING, "WARNING: shudown failed: " + e);
         }
      }
   }

   protected void shutdown(OutputStream os) {
      try {
         SocketOps.shutdown(os);
      } catch (IOException e) {
         if (Debug.on) {
            Debug.println(Debug.WARNING, "WARNING: shudown failed: " + e);
         }
      }
   }

}
