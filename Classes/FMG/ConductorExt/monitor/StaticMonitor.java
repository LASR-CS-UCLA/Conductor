package FMG.ConductorExt.monitor;

import java.io.*;
import java.util.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.monitor.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.util.PropsLoader;
import FMG.Conductor.util.Debug;

/**
 * This class implements a static monitor.  No actual node monitoring 
 * is done.  The information passed to the planner includes that passed
 * to <code>getLocalInfo()</code> and information obtained from a
 * properties file.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.10 $
 */

public class StaticMonitor extends EnvMonitor {

   static PropsLoader propsLoader;

   static Properties defaultProps;

   static String PROT_SPECIFIC_CONFIG_FILE_PREFIX = 
                                "StaticMonitor.ConfigFile.";

   static String DEFAULT_INFO_FILE = 
               Conductor.getFilenameProperty("StaticMonitor.DefaultConfigFile", 
                                             "./config/NodeInfo");

   static {
      try {
         propsLoader = new PropsLoader(true);
         defaultProps = propsLoader.getProps(DEFAULT_INFO_FILE);
      } catch (IOException e) {
         System.err.println("StaticMonitor: failed to load default "+
                            "info file '" + DEFAULT_INFO_FILE + 
                            "' (" + e + ")");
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
    * @param prevInterface The interface to use to talk with the previous node.
    * @param nextNode The id of the next node in the planning path. 
    * @param nextInterface The interface to use to talk with the next node.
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
                                    NodeID prevNode, NodeID prevInterface,
                                    NodeID nextNode, NodeID nextInterface,
                                    NodeID srcNode, int srcPort,
                                    NodeID dstNode, int dstPort,
                                    boolean isPlanner, boolean isRoot) {
      PlanningInfo pi = PlanningInfo.getNewMessage(connID, nodeID, 
                                                   prevNode, prevInterface,
                                                   nextNode, nextInterface,
                                                   isPlanner, isRoot);
      String filename = Conductor.getFilenameProperty(
                              PROT_SPECIFIC_CONFIG_FILE_PREFIX + dstPort, 
                              DEFAULT_INFO_FILE);

      try {
         pi.copyInfo(propsLoader.getProps(filename));
      } catch (IOException e) {
         Debug.println(Debug.WARNING, "Failed to load '" + filename + 
                                      "', using previously loaded defaults.");
         pi.copyInfo(defaultProps);
      }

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
}
