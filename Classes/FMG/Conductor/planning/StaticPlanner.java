package FMG.Conductor.planning;

import java.util.*;
import java.io.*;

import FMG.Conductor.planning.messages.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.Conductor;

/**
 * The StaticPlanner is a simple example of a planner that is very useful
 * for debugging and demonstration purposes.  The plan, in this case, is a
 * predetermined set of adaptors described in an input file.
 * <p>
 * The input file is read at startup and contains a list of adaptors to run 
 * on each node in each direction.  The name of the file is determined
 * by the propterty <i>StaticPlanner.ConfigFile</i>.  The default file
 * name is "./adaptors.cfg".  The file consists of two sections.  Lines
 * in the first section begin with a plus ('+') and indicate the adaptors
 * to deply in the upstream direction.  Each line contains a space-delimeted
 * list of fully-qualified adaptor class names.  Lines in the second
 * section begin with a minus ('-') and indicate the adpators to deploy
 * in the downstream direction.  The format is the same as the first
 * section.  There <b>MUST</b> be the same number of lines in the first
 * and second sections.
 * <p>
 * Each time planning occurs, the StaticPlanner instance keeps track of the
 * nodes that are involved in the connection as indicated by calls to 
 * <code>addInfo()</code>.  Adaptors listed in the configuration file
 * are assigned positionally to the nodes identified in the connection.
 * The adaptors listed on the first line of each section are assigned
 * to the up and downstream flows of the client node.  The adaptors
 * on the second line of each section are assigned to the next node, and
 * so one.  If there are more lines in the config file than nodes,
 * some adpators will not be deployed.  If there are more nodes than lines
 * in the config rile, an error will result.  The resulting plan is returned
 * in the call to <code>formulatePlan()</code>.
 * <p>
 * <b>Warning:</b> Since the StaticPlanner is intended for debuggin and
 * demo purposes, it is not very robust or forgiving, nor is it very
 * user-friendly.  Use it at your own risk.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.10 $
 */

public class StaticPlanner extends Planner {

   /**
    * This class is a container for a planning configuration that has been
    * read out of a configuration file.  Two vectors are provided, one for
    * each direction of flow.  Each vector element is an array of strings
    * specifying the adaptors to execute on a given node.
    */
   private class PlanningConfig {
      Vector upConfig = new Vector();
      Vector downConfig = new Vector();
   }

   /** The name of the configuration file for this class. */
   private static final String DEFAULT_CONFIG_FILE = 
           Conductor.getProperty("StaticPlanner.ConfigFile", "./adaptors.cfg");

   /** 
    * Indicates whether or not all nodes should be included in the plan.  
    * If false, any node that doesn't have adaptors in either direction 
    * will not be included in the plan.  The default value is false.
    */
   private static final boolean INCLUDE_ALL_NODES =
          Conductor.getBooleanProperty("StaticPlanner.IncludeAllNodes", false);

   /** The plan currently being formulated. */
   protected PlanDistro plan;

   /** The version number for the next plan. */
   protected int version = 0;

   /** A count of the number of nodes we have added in addInfo(). */
   private int nodeNum;

   /** The config to use for this instance of the planner. */
   protected PlanningConfig config;

   /** The defalt config to use if no specific config was specified */
   static PlanningConfig defaultConfig;

   /** An table containing previously read configurations. */
   static SparseTable configurations = new SparseTable();

   /**
    * Create a StaticPlanner.  Obtain the configuration for this object.
    */
   public StaticPlanner(ConnID connID, NodeID sourceAddr, int sourcePort, 
                                       NodeID destAddr, int destPort) {
      super(connID);

      config = (PlanningConfig) configurations.get(destPort);

      if (config == null) {
         String configFileName = Conductor.getProperty(
                                    "StaticPlanner.ConfigFile." + destPort);

         if (configFileName != null) {
            config = readConfigFile(configFileName);
         } else {
            if (defaultConfig == null) {
               defaultConfig = readConfigFile(DEFAULT_CONFIG_FILE);
            }

            config = defaultConfig;
         }

         configurations.put(destPort, config);
      }
   }

   /**
    * Read a list of adaptors from a line in the configuration file and
    * digest it into a set of strings, one for each adaptor class name.  
    * Note that the leading plus or minus has already been read.  This 
    * method creates an array of the tokenized adaptor class names and
    * then adds that array to the vector (which is really either upConfig
    * or downConfig).
    * @param config A reader already opened on the config file and positioned
    *               just after the leading plus or minus.
    * @param list A vector to fill in with the tokenized strings from the line.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while reading the
    *                                config file.
    */
   private static void readAdaptorsForNode(BufferedReader config, Vector list) 
                                                        throws IOException {
      String line = config.readLine();
      StringTokenizer st = new StringTokenizer(line," \t\n\r", false);
      String[] adaptors = new String[st.countTokens()];
      int i = 0;

      while (st.hasMoreTokens()) {
         adaptors[i++] = st.nextToken();
      }

      list.addElement(adaptors);
   }

   /**
    * Read the config file and populate upConfig and downConfig with
    * arrays of classes to install on individual nodes.  If an error
    * occurs while reading the file, <code>System.exit()</code> will be 
    * called!!!
    * @return No return value.
    */
   private PlanningConfig readConfigFile(String fileName) {
      PlanningConfig config = new PlanningConfig();

      try {
         BufferedReader in = new BufferedReader(new FileReader(fileName));
         int numNodes = 0;

         while (in.read() == '+') {
            numNodes++;
            readAdaptorsForNode(in, config.upConfig);
         }

         for (int i = 0; i<numNodes; i++) {
            if (i > 0) {
               in.read();
            }
            readAdaptorsForNode(in, config.downConfig);
         }

         in.close();

      } catch (IOException e) {
         System.err.println("Error reading config file (" +
                            fileName + "): " + e);
         System.exit(1);
      }

      return config;
   }

   /**
    * This method is called for each node that is present in the
    * connection.  It builds a plan as it goes, assigining adaptors
    * designated in upConfig and downConfig to the given node.  
    * <p>
    * <b>Note,</b> this class currently assumes that this method will be 
    * called with node information in order.  I.e., the first call will be 
    * for the first node and the last call will be for the last node.  This
    * assumption will not hold forever.  It is possible to put the nodes
    * in order using the <i>next</i> and <i>prev</i> members of PlanningInfo.
    * @param pi The planning information for one of the nodes along the path.
    * @return No return value.
    */
   public void addInfo(PlanningInfo pi) {
      if (plan == null) {
         plan = PlanDistro.getNewMessage(connID, version++);
         nodeNum = 0;
      }

      String[] upAdaptors = (String[]) config.upConfig.elementAt(nodeNum);
      String[] downAdaptors = (String[]) config.downConfig.
                                                       elementAt(nodeNum++);

      // TODO: once we can handle different nodes in each direction 
      //       (reliably), we really should consider each direction 
      //       individuallly
      //
      // Other than first and last node, don't include nodes that don't have
      // adaptors in either direction
      if (INCLUDE_ALL_NODES ||
          (upAdaptors.length != 0) || (downAdaptors.length != 0) || 
          (pi.nextNode.isNull()) || (pi.prevNode.isNull())) {
         // add info into plan
         plan.addNode(pi.node, upAdaptors, Direction.up);
         plan.insertNode(pi.node, downAdaptors, Direction.down);
      }
   }

   /**
    * Return the plan that was being formulated thus-far from calls
    * to addInfo().
    * @return The plan we formulated.
    */
   public PlanDistro formulatePlan() {
      PlanDistro tempPlan = plan;
      plan = null;

      return tempPlan;
   }
}
