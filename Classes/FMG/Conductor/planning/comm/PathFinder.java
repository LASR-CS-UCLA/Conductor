package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.messages.PathRequest;
import FMG.Conductor.comm.ConnID;

public class PathFinder {
   DatagramSocket out;
   InetAddress localAddress;

   public PathFinder() {
      /* initialize localAddress */
      try {
         localAddress = InetAddress.getLocalHost();
      } catch (UnknownHostException e) {
         throw new RuntimeException("Couldn't get local host info: " + e);
      }

      /* set up outgoing socket */
      try {
         out = new DatagramSocket();
      } catch (SocketException e) {
          throw new RuntimeException("Could not set up socket: " + e);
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

   public synchronized void sendPathRequest(ConnID connID, InetAddress source, 
                                     InetAddress targetAddr, int targetPort) 
                                               throws IOException {
      PathRequest pr = new PathRequest(connID, source, 
                                       targetAddr, targetPort, localAddress);
      out.send(makePacket(pr));
   }
}
