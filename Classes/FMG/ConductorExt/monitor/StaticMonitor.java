package FMG.Conductor.extensions.monitor;

import java.io.*;
import java.util.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.monitor.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;

/**
 * This class implements a static monitor.  No actual node monitoring 
 * is done.  The information passed to the planner includes that passed
 * to <code>getLocalInfo()</code> and information obtained from a
 * properties file.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 */

public class StaticMonitor extends EnvMonitor {

   static Properties staticInfo = new Properties();

   static String STATIC_INFO_FILE = 
               Conductor.getFilenameProperty("StaticMonitor.ConfigFile", 
                                             "./config/planning_info.cfg");

   static {
      try {
         File infoFile = new File(STATIC_INFO_FILE);
         FileInputStream fis = new FileInputStream(infoFile);
         staticInfo.load(fis);
         fixQuotedValues(staticInfo);
      } catch (IOException e) {
         System.err.println("StaticMonitor: failed to load info file '" +
                            STATIC_INFO_FILE + "' (" + e + ")");
         System.exit(1);
      }
   }

   /**
    * This method returns a PlanningInfo message containing only the
    * data passed to it.  It is called by the Path object to gather
    * the status of the node and links for forwarding to the planner.
    * @param connID The id of the connection for which planning is occurring.
    * @param nodeID The local nodeID.
    * @param prevNode The id of the previous node in the planning path.
    * @param nextNode The id of the next node in the planning path. 
    * @param srcNode The id of the ultimate connection source.
    * @param srcPort The port number of the ultimate connection source.
    * @param dstNode The id of the ultimate connection destination.
    * @param dstPort The port number of the ultimate connection destination.
    * @param isPlanner A boolean indicating whether this is the last node
    *                  in the planning path.  If so, nextNode is probably 
    *                  null or invalid.
    * @param isRoot A boolean indicating whether this is the first node
    *               in the planning path.  If so, nextNode is probably null
    *               or invalid.
    * @return A message object containing the planning data and the
    *         statically defined node/link info from the config file.
    */
   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID nextNode, 
                                    NodeID srcNode, int srcPort,
                                    NodeID dstNode, int dstPort,
                                    boolean isPlanner, boolean isRoot) {
      PlanningInfo pi = PlanningInfo.getNewMessage(connID, nodeID, 
                                                   prevNode, nextNode, 
                                                   isPlanner, isRoot);
      pi.copyInfo(staticInfo);

      return pi;
   }

   /**
    * This method is called to register a new output stream.  In this case,
    * it does nothing.
    * @param nextNode The id of the node to which this output stream flows.
    * @param outputStream The output stream that was created.
    * @return No return value.
    */
   public synchronized void registerOutputStream(NodeID nextNode, 
                                    BasicMessageOutputStream outputStream) {
   }

   /**
    * This method is called to unregister an output stream.  In this case,
    * it does nothing.
    * @param outputStream The output stream that has closed.
    * @return No return value.
    */
   public synchronized void unregisterOutputStream(
                                    BasicMessageOutputStream outputStream) {
   }

   /**
    * This method is called to register a new datapath.  In this case, it
    * does nothing.
    * @param connID The id of the connection this datapath is associated with.
    * @param nextNode The next node along the path.
    * @param request The expected data parameters for this connection.
    * @return No return value.
    */
   public synchronized void registerDatapath(ConnID connID, NodeID nextNode, 
                                             LinkParams request) {
   }

   /**
    * This method is called to unregister a datapath.  In this case, it
    * does nothing.
    * @param connID The id of the connection this datapath is associated with.
    * @param nextNode The next node along the path.
    * @return No return value.
    */
   public synchronized void unregisterDatapath(ConnID connID,  
                                                   NodeID nextNode) {
   }

   private static void fixQuotedValues(Hashtable table) {
      Enumeration keys = table.keys();
      while (keys.hasMoreElements()) {
         String k = (String) keys.nextElement();
         String val = (String) table.get(k);

         int len = val.length();
      
         if ((len > 1) && (val.charAt(0) == '"') &&
                          (val.charAt(len-1) == '"')) {
            table.put(k, val.substring(1, len-1));
         }
      }
   }

}
