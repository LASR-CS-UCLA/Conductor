package FMG.Conductor.planning;

import java.util.*;
import java.io.*;

import FMG.Conductor.planning.messages.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.Conductor;

public class StaticPlanner extends Planner {

   private static final String CONFIG_FILE = 
           Conductor.getProperty("StaticPlanner.ConfigFile", "./adaptors.cfg");

   protected PlanDistro plan;     /* plan being formulated */
   protected int version = 0;

   private int nodeNum;    /* counts nodes as we add them */

   /*
    * Vectors of adaptor lists.  Each element of each list is an array
    * of strings.  Each string is the name of one of the adaptors to install
    * on a node.
    */
   Vector upConfig = new Vector();
   Vector downConfig = new Vector();

   public StaticPlanner(ConnID connID) {
      super(connID);
      readConfigFile();
   }

   private void readAdaptorsForNode(BufferedReader config, Vector list) 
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

   private void readConfigFile() {
      try {
         BufferedReader config = new BufferedReader(
                                  new FileReader(CONFIG_FILE));
         int numNodes = 0;

         while (config.read() == '+') {
            numNodes++;
            readAdaptorsForNode(config, upConfig);
         }

         for (int i = 0; i<numNodes; i++) {
            if (i > 0) {
               config.read();
            }
            readAdaptorsForNode(config, downConfig);
         }

         config.close();
      } catch (IOException e) {
         System.err.println("Error reading config file (" +
                            CONFIG_FILE + "): " + e);
         System.exit(1);
      }
   }

   public void addInfo(PlanningInfo pi) {
      if (plan == null) {
         plan = PlanDistro.getNewMessage(connID, version++);
         nodeNum = 0;
      }

      String[] upAdaptors = (String[]) upConfig.elementAt(nodeNum);
      String[] downAdaptors = (String[]) downConfig.elementAt(nodeNum++);

      // TODO: once we can handle different nodes in each direction 
      //       (reliably), we really should consider each direction 
      //       individuallly
      //
      // Other than first and last node, don't include nodes that don't have
      // adaptors in either direction
      if ((upAdaptors.length != 0) || (downAdaptors.length != 0) || 
          (pi.nextNode.isNull()) || (pi.prevNode.isNull())) {
         // add info into plan
         plan.addNode(pi.node, upAdaptors, Direction.up);
         plan.insertNode(pi.node, downAdaptors, Direction.down);
      }
   }

   public PlanDistro formulatePlan() {
      PlanDistro tempPlan = plan;
      plan = null;

      return tempPlan;
   }
}
