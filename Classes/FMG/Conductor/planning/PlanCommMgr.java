package FMG.Conductor.planning;

import java.net.InetAddress;
import java.net.Socket;
import java.util.Hashtable;
import java.io.IOException;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.comm.*;
import FMG.Conductor.util.Debug;

public class PlanCommMgr {

   protected Hashtable commObjs = new Hashtable();
   protected PathFinder pathFinder = new PathFinder();

   public PlanCommMgr() {
      PlanCommServer.createAndStart(this);
      PathAcceptor.createAndStart();
   }

   public void acceptIncoming(Socket s) {
      try {
         PlanComm co = new PlanComm(s, this);
         NodeID node = new NodeID(s.getInetAddress());

         if (Debug.level > Debug.PATH_OPEN_CLOSE) {
            Debug.println("Accepted new path to " + node);
         }

         /* TODO: what do we do if this address is already in the list? */
         commObjs.put(node, co);
      } catch (IOException e) {
         // failed to create new PlanComm();
         if (Debug.level > Debug.WARNING) {
            Debug.println("WARNING: failure accepting planning connection");
         }
      }
   }

   // called by the comm obj to remove itself upon failure
   public synchronized void removeCommObj(NodeID node) {
      commObjs.remove(node);
   }

   /* find it, create one if not found */
   synchronized PlanComm getCommObj(NodeID node) {
      PlanComm co = (PlanComm) commObjs.get(node);

      if (co == null) {
         try {
            if (Debug.level > Debug.PATH_OPEN_CLOSE) {
               Debug.println("Creating new path to " + node);
            }

            co = new PlanComm(node.getAddress(), this);
            commObjs.put(node, co);
         } catch (IOException e) {
            if (Debug.level > Debug.PATH_OPEN_CLOSE) {
               Debug.println("Failed (" + e +
                             ") to create planning connection to " + node);
            }
            return null;
         }
      }

      return co;
   }

   /* find it, return null if not found */
   synchronized PlanComm lookupCommObj(NodeID node) {
      return (PlanComm) commObjs.get(node);
   }

   public void seekPath(ConnID connID, NodeID sourceAddr, int sourcePort,
                        NodeID targetAddr, int targetPort) {
      // Try twice.  The first error may be from a previous request.
      for (int i = 0; i < 2; i++) {
         try {
            pathFinder.sendPathRequest(connID, sourceAddr, sourcePort, 
                                               targetAddr, targetPort);
            // success, we're done
            break;
         } catch (IOException e) {
            if (Debug.level > Debug.WARNING) {
               Debug.println("Exception sending path request: " + e);
            }
         }
      }
   }
}
