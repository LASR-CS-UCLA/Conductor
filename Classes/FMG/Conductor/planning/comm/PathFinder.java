package FMG.Conductor.planning.comm;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.messages.PathRequest;
import FMG.Conductor.comm.*;

/**
 * The PathFinder class is the agent that looks for Conductor-enabled
 * nodes along the way to a designated endpoint.  For each call to
 * sendPathRequest(), a PathRequest message is sent in a UDP packet 
 * toward a target node.  It is assumed that any Conductor-enabled nodes 
 * between us and the target will intercept the packet, forward it along 
 * to the server, and create a planning connection back to this node.
 * The interception capability is implemented by the PathAcceptor 
 * object/thread.
 * <p>
 * Note: An alternative design would be to simply create a new planning
 * connection to the endpoint and expect any Conductor-enabled
 * nodes along the path to capture the connection through a transparent
 * proxy capability.  However, this would create a new connection for
 * each planning path.  By sending a UDP packet, we can discover our
 * neighbor without creating a TCP connection.  The neighbor can then
 * determine whether to use an existing TCP connection or to create a new
 * one.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.9 $
 *
 * @see FMG.Conductor.planning.comm.PathAcceptor
 * @see FMG.Conductor.planning.messages.PathRequest
 */

public class PathFinder {

   /** The socket used for sending the UDP packets */
   DatagramSocket out;

   /** A cached copy of our local address */
   NodeID localAddress = NodeID.getNewLocalID();

   /**
    * Create a new PathFinder object.  Normally, only one of these will
    * be needed in the system.
    */
   public PathFinder() {

      /* set up outgoing socket */
      try {
         out = new DatagramSocket();
      } catch (SocketException e) {
          throw new RuntimeException("Could not set up socket: " + e);
      }
   }

   /**
    * Package a PathRequest into a DatagramPacket.  The message is 
    * "serialized" by asking it to write itself to a ByteArrayOutputStream,
    * the result of which is placed in the packet.  A new DatagramPacket is 
    * created for each message to avoid a Java bug.
    * @param pr The PathRequest message that we are trying to package into
    *           a datagram packet.
    * @return A new DatagramPacket object containing a "serialized" form of
    *         the given PathRequest message.
    */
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

   /**
    * Send a "path request" toward the target node.  The request will
    * contain the key details of the connection: the id, the source and
    * source port, and the destination (target) and destination port.
    * A UDP packet will be generated, containing the request, and it
    * will be sent toward the target node.  It is expected that if any
    * Conductor-enabled nodes are between the local node and the destination,
    * this packet will be intercepted and eventually forwarded.
    * @param connID The id of the connection we are trying to form a path for.
    * @param sourceAddr The source address of the connection.
    * @param sourcePort The source port number of the connection.
    * @param targetAddr The target (destination) address of the connection.
    * @param targetPort The target port number of the connection.
    * @return No return value.
    * @exception java.io.IOException if the send() call fails.
    * @see java.net.DatagramSocket#send
    */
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
