package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.messages.PathRequest;
import FMG.Conductor.comm.*;

public class PathFinder {
   DatagramSocket out;
   NodeID localAddress = NodeID.getNewLocalID();

   public PathFinder() {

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
         pr.sendSelf(os);
         os.flush();
      } catch (IOException e) {
         System.err.println("Error writing packetizing PathRequest: " + e);
      }
      buf = baos.toByteArray();

      /* put buf in a packet and return */
      return new DatagramPacket(buf, buf.length, 
                                pr.targetAddr.getAddress(), 
                                PathAcceptor.ACCEPTOR_PORT);
   }

   public synchronized void sendPathRequest(ConnID connID, 
                                     NodeID sourceAddr, int sourcePort,
                                     NodeID targetAddr, int targetPort) 
                                               throws IOException {
      PathRequest pr = (PathRequest) PathRequest.getNewMessage(connID, 
                                       sourceAddr, sourcePort, 
                                       targetAddr, targetPort, localAddress);
      out.send(makePacket(pr));
      pr.recycle();
   }
}
