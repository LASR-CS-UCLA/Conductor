package FMG.Conductor.comm;

import java.net.*;
import java.io.*;
import FMG.Conductor.net.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.planning.messages.RootStartup;
import FMG.Conductor.dataflow.*;

public class Interceptor extends Thread {
   ServerSocket server;
   DataCommMgr dcm = DataCommMgr.getDataCommMgr();

   public Interceptor(int port) {
      try {
         server = new ServerSocket(0);
         ServerSocketControl.addProxyPort(server, port);
      } catch (IOException e) {
         throw new RuntimeException("Couldn't create interceptor socket: " + e);
      }
   }

   public void run() {
      while (true) {
         try {
            Socket s = server.accept();
            ConnID id = new ConnID();
System.out.println("Intercepted a connection for " +
                   SocketControl.getLocalAddress(s) + " " +
                   SocketControl.getLocalPort(s));

            /* setup flow and attach */
            Flow.createIfNeeded(id);
            dcm.acceptRawIncoming(id, s);

            /* setup flow and start planning */
            Path p = new Path(id, InetAddress.getLocalHost(),
                              SocketControl.getLocalAddress(s), 
                              SocketControl.getLocalPort(s));
            p.handleMessage(new RootStartup(id));
         } catch (IOException e) {
            System.out.println("interceptor accept failed: " + e);
         }
      }
   }
}
