package FMG.Conductor.dataflow.comm;

import java.net.*;
import java.io.*;

import FMG.IPcept.*;
import FMG.Conductor.planning.Path;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.Debug;

/**
 * The Interceptor class implements a thread that intercepts connections 
 * from the local machine that are bound for a particular remote port.
 * The IPcept mechanism is used to actually intercept connections.  This
 * thread simply accepts connections from a properly configured socket
 * and hands them off to the IOManager and Path objects.
 * <p>
 * There may be more than one Interceptor object in the system at a time.
 * In particular, there will be one per port number being intercepted.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.17 $
 *
 * @see FMG.IPcept.ServerSocketControl
 * @see FMG.Conductor.dataflow.IOManager
 * @see FMG.Conductor.planning.Path
 */

public class Interceptor extends Thread {

   /** The server socket upon which to accept connections */
   ServerSocket server;

   /** The address of the local node */
   NodeID localhost = NodeID.getNewLocalID();

   /**
    * Create a new interceptor to grab connections bound for a specific
    * remote port number.  A server socket is created and the IPcept
    * classes are used to set up proxying of the desired port.  This 
    * constructor should normally be called by <code>createAndStart()</code> 
    * so that the thread is actually started up.
    * @param port The number of the remote port of interest.
    */
   protected Interceptor(int port) {
      if (Debug.level > Debug.DEBUG_AID) {
         setName("Interceptor(" + port + ")");
      }

      try {
         server = new ServerSocket(0);
         ServerSocketControl.addProxyPort(server, port);
      } catch (IOException e) {
         System.err.println("Couldn't create interceptor socket: " + e);
         if (System.getProperty("user.name").equals("root")) {
            System.err.println("   Probable solution: start the IPcept " + 
                                  "module!");
         } else {
            System.err.println("   Probable solution: run as root!");
         }
         System.exit(1);
      }
   }

   /**
    * Create a new Interceptor thread and start it up.
    * @param port The number of the remote port of interest.
    * @return No return value.
    */
   public static void createAndStart(int port) {
      Interceptor cept = new Interceptor(port);
      cept.setPriority(MIN_PRIORITY);
      cept.start();
   }

   /**
    * This method is the main loop for the interceptor thread.  For each 
    * loop iteration, wait for a connection, give it a new unique id, 
    * figure out where it came from and where it wants to go to, notify the 
    * IOManager, create a Path object, and trigger planning.
    * @return No return value.  In fact, it should never return.
    */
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
