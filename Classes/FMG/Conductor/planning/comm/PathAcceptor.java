package FMG.Conductor.planning.comm;

import java.net.*;
import java.io.*;

import FMG.Conductor.planning.messages.PathRequest;
import FMG.Conductor.planning.Path;

public class PathAcceptor extends Thread {
   DatagramSocket in;
   static final int ACCEPTOR_PORT = 4444;
   InetAddress localAddress;

   static final int BUFSIZE = 1000;
   byte[] buf = new byte[BUFSIZE];
   DatagramPacket pack = new DatagramPacket(buf,buf.length);

   protected PathAcceptor() {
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
pack = new DatagramPacket(buf,buf.length);
      in.receive(pack);

      System.out.println("Got packet of length " + pack.getLength() + 
                         " from " + pack.getAddress());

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
            System.out.println("Waiting for next request");
            pr = getNextRequest();
            System.out.println("Got a request");

            path = Path.findPath(pr.connID);
            if (path == null) {
               path = new Path(pr.connID, pr.source, pr.targetAddr, 
                               pr.targetPort);
            }

            path.handleMessage(pr);
            pr.recycle();

            System.out.println("Request Handled");

         } catch (IOException e) {
            System.err.println("Error reading from finder socket:" + e);
         }
      }
   }
}
