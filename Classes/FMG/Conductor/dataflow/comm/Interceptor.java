package FMG.Conductor.dataflow.comm;

import java.net.*;
import java.io.*;

import FMG.IPcept.*;
import FMG.Conductor.planning.Path;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.Debug;

public class Interceptor extends Thread {
   ServerSocket server;
   NodeID localhost = NodeID.getNewLocalID();

   protected Interceptor(int port) {
      if (Debug.level > Debug.DEBUG_AID) {
         setName("Interceptor(" + port + ")");
      }

      try {
         server = new ServerSocket(0);
         ServerSocketControl.addProxyPort(server, port);
      } catch (IOException e) {
         System.err.println("Couldn't create interceptor socket: " + e);
         System.err.println("   Probable solution: start the IPcept module!");
         System.exit(1);
      }
   }

   public static void createAndStart(int port) {
      Interceptor cept = new Interceptor(port);
      cept.setPriority(MIN_PRIORITY);
      cept.start();
   }

   public void run() {

      ConnID id = new ConnID();

      while (true) {
         try {
            Socket s = server.accept();
            id.makeNewUnique();

            if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
               Debug.println("Intercepted a connection for " +
                               SocketControl.getLocalAddress(s) + " " +
                               SocketControl.getLocalPort(s));
            }

            /* setup endpoint */
            IOManager.createRawClient(s, id);

            NodeID sourceAddr = new NodeID(SocketControl.getPeerAddress(s));
            if (sourceAddr.isLoopback()) {
               sourceAddr = localhost;
            }
            int sourcePort = SocketControl.getPeerPort(s);
            NodeID destAddr = new NodeID(SocketControl.getLocalAddress(s));
            int destPort = SocketControl.getLocalPort(s);

            /* setup path and start planning */
            Path p = new Path(id, sourceAddr, sourcePort, destAddr, destPort);
            p.triggerPlanning();
         } catch (IOException e) {
            System.err.println("interceptor accept failed: " + e);
         }
      }
   }
}
