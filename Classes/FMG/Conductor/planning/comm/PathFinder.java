package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.messages.PathRequest;
import FMG.Conductor.planning.PathID;

public class PathFinder {
   DatagramSocket out;
   InetAddress localAddress;

   public PathFinder() {
      /* initialize localAddress */
      try {
         localAddress = InetAddress.getLocalHost();
      } catch (UnknownHostException e) {
         System.err.println("Couldn't get local host info: " + e);
         System.exit(1);
      }

      /* set up outgoing socket */
      try {
         out = new DatagramSocket();
      } catch (SocketException e) {
          System.err.println("Could not set up socket: " + e);
          System.exit(1);
      }
   }

   protected DatagramPacket makePacket(PathRequest pr) {
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ObjectOutput oo;
      byte[] buf;

      try {
         DataOutputStream os = new DataOutputStream(baos);
         pr.writeToStream(os);
         os.flush();
      } catch (IOException e) {
         System.out.println("Error writing packetizing PathRequest: " + e);
      }
      buf = baos.toByteArray();

      /* put buf in a packet and return */
      return new DatagramPacket(buf, buf.length, 
                                pr.targetAddr, PathAcceptor.ACCEPTOR_PORT);
   }

   public synchronized void sendPathRequest(PathID pathID, InetAddress source, 
                                     InetAddress targetAddr, int targetPort) 
                                               throws IOException {
      PathRequest pr = new PathRequest(pathID, source, 
                                       targetAddr, targetPort, localAddress);
      out.send(makePacket(pr));
   }
}
