package FMG.Conductor.planning;

import java.util.*;
import java.io.*;

import FMG.Conductor.planning.messages.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.security.*;

public class Planner {

   private static final String CONFIG_FILE = "./adaptors.cfg";

   protected PlanDistro plan;     /* plan being formulated */
   protected int version = 0;
   protected ConnID connID = new ConnID();

   private int nodeNum;    /* counts nodes as we add them */

   /*
    * Vectors of adaptor lists.  Each element of each list is an array
    * of strings.  Each string is the name of one of the adaptors to install
    * on a node.
    */
   Vector upConfig = new Vector();
   Vector downConfig = new Vector();

   public Planner(ConnID connID) {
      this.connID.copy(connID);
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
         System.out.println("Error reading config file (" +
                            CONFIG_FILE + "): " + e);
         System.exit(1);
      }
   }

   public void addInfo(NodeID node) {
      if (plan == null) {
	//plan = PlanDistro.getNewMessage(connID, version++);
	 plan = new PlanDistro(version++);
         nodeNum = 0;
      }

      // add info toward plan
      plan.addNode(node, (String[]) upConfig.elementAt(nodeNum), 
                         Direction.up);
      plan.insertNode(node, (String[]) downConfig.elementAt(nodeNum++), 
                            Direction.down);
   }

  // Set the plan based on a list of PlanningInfo
   public void update(Enumeration piList) {
     while (piList.hasMoreElements()) { 
       PlanningInfo pi = (PlanningInfo)piList.nextElement();
       addInfo(pi.node);
     }
     addInfo(NodeID.getNewLocalID());
   }

  /*
   public PlanDistro formulatePlan() {
      PlanDistro tempPlan = plan;
      plan = null;

      return tempPlan;
   }
   */

  public SecPlanDistro formulateSecPlan(SecurityBox sbox) {
     return SecPlanDistro.getNewMessage(connID, plan, sbox);
  }

}
