package FMG.Conductor.comm;

import java.net.*;
import java.io.*;
import FMG.Conductor.net.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.planning.messages.RootStartup;

public class Interceptor extends Thread {
   ServerSocket server;

   public Interceptor(int port) {
      try {
         server = new ServerSocket(0);
         ServerSocketControl.addProxyPort(server, port);
      } catch (IOException e) {
         System.err.println("Couldn't create interceptor socket: " + e);
         System.exit(1);
      }
   }

   public void run() {
      while (true) {
         try {
            Socket s = server.accept();
            PathID id = new PathID();
System.out.println("Intercepted a connection for " +
                   SocketControl.getLocalAddress(s) + " " +
                   SocketControl.getLocalPort(s));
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
