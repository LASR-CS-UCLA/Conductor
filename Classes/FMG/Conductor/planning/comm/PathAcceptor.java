package FMG.Conductor.planning.comm;

import java.net.*;
import java.io.*;

import FMG.Conductor.planning.messages.PathRequest;
import FMG.Conductor.planning.Path;
import FMG.Conductor.Conductor;
import FMG.Conductor.util.Debug;

public class PathAcceptor extends Thread {
   DatagramSocket in;
   public static final int ACCEPTOR_PORT = 
                             Conductor.getIntProperty("AcceptorPort", 4444);
   InetAddress localAddress;

   static final int BUFSIZE = 1000;
   byte[] buf = new byte[BUFSIZE];
   DatagramPacket pack = new DatagramPacket(buf,buf.length);

   protected PathAcceptor() {
      if (Debug.level > Debug.DEBUG_AID) {
         setName("PathAcceptor");
      }

      try {
         in = new DatagramSocket(ACCEPTOR_PORT);
      } catch (SocketException e) {
         throw new RuntimeException("Couldn't create path finder socket " + e);
      }

      try {
         localAddress = InetAddress.getLocalHost();
      } catch (UnknownHostException e) {
         throw new RuntimeException("Couldn't get local host info: " + e);
      }
   }

   public static void createAndStart() {
      PathAcceptor pa = new PathAcceptor();
      pa.setPriority(MIN_PRIORITY);
      pa.start();
   }

   protected PathRequest getNextRequest() throws IOException {
      //TODO: see if we can avoid creating a new packet every time
      pack = new DatagramPacket(buf,buf.length);
      in.receive(pack);

      DataInputStream is = new DataInputStream(
                                   new ByteArrayInputStream(pack.getData(), 0, 
                                                            pack.getLength()));

      return (PathRequest) PathRequest.getNewMessage(is);
   }

   public void run() {
      PathRequest pr;
      Path path;

      while (true) {
         try {
            pr = getNextRequest();

            path = Path.findPath(pr.connID);
            if (path == null) {
               path = new Path(pr.connID, pr.sourceAddr, pr.sourcePort, 
                                          pr.targetAddr, pr.targetPort);
            }

            path.handleMessage(pr);

         } catch (IOException e) {
            System.err.println("Error reading from finder socket:" + e);
         }
      }
   }
}
