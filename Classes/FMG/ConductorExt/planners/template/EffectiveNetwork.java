package FMG.Conductor.extensions.planners.template;

import FMG.Conductor.planning.messages.PlanDistro;
import FMG.Conductor.util.Direction;

class EffectiveNetwork {

   int numNetworkNodes;
   int numTemplateNodes;

   int nodeToTemplateNode[];
   int templateNodeToNode[];
   int linkToTemplateLink[];

   NetworkModel network;
   Template template;

   EffectiveNetwork(NetworkModel net, Template t, int nodeAssignments[]) {
      numNetworkNodes = net.getNumNodes();
      numTemplateNodes = t.getNumNodes();

      /*
       * Build an array that gives us the corresponding template node for
       * each physical node.  If there is none, -1 is recorded.
       */
      nodeToTemplateNode = new int[numNetworkNodes];
      for (int i=0; i<numNetworkNodes; i++) {
         nodeToTemplateNode[i]=-1;
      }
      for (int i=0; i<numTemplateNodes; i++) {
         nodeToTemplateNode[nodeAssignments[i]] = i;
      }

      /*
       * Save the input array which tells us which physical node has been
       * assigned to each template node.
       */
      templateNodeToNode = new int[numTemplateNodes];
      for (int i=0; i<numTemplateNodes; i++) {
         templateNodeToNode[i] = nodeAssignments[i];
      }

      /*
       * Record the correspondance between physical links and template links.
       * The physical link number is the index and the template link number
       * is the recorded value.  -1 is recorded if the link is not between 
       * adapting nodes.
       *
       * Note that * the reverse mapping array doesn't exist because it 
       * would have a one-to-many relationship.
       */
      linkToTemplateLink = new int[numNetworkNodes-1];
      for (int i=0; i<numNetworkNodes-1; i++) {
         linkToTemplateLink[i] = -1;
      }
      for (int i=0; i<numTemplateNodes-1; i++) {
         for (int j=nodeAssignments[i]; j<nodeAssignments[i+1]; j++) {
            linkToTemplateLink[j]=i;
         }
      }

      network = net;
      template = t;
   }

   protected boolean hasSufficientNodeResources() {
      // for each node in the template
      for (int i = 0; i<numTemplateNodes; i++) {

         // verify required adaptors are present on this node
         ItemList adaptors = 
                      network.getAvailableAdaptors(templateNodeToNode[i]);
         if (! (adaptors.containsAll(template.getUpAdaptorsForNode(i)) &&
                adaptors.containsAll(template.getDownAdaptorsForNode(i)))
            ) {
               return false;
         }

         // verify this node has sufficient resources
         if (! template.getNodeRequirements(i).verify(
                    network.getNodeResources(templateNodeToNode[i]))) {
            return false;
         }
      }

      return true;
   }

   // verify that the effective link qualities match user requirements
   protected boolean meetsUserRequirements(Requirements requirements) {
      AttributeList[] linkQuals = new AttributeList[numNetworkNodes-1];
      for (int i=0; i<numNetworkNodes-1; i++) {
         linkQuals[i] = network.getLinkQualities(i);
      }

      AttrModList[] linkMods = new AttrModList[numNetworkNodes-1];
      for (int i=0; i<numNetworkNodes-1; i++) {
         if (nodeToTemplateNode[i] != -1) {
            linkMods[i] = template.getLinkMods(nodeToTemplateNode[i]);
         } else {
            linkMods[i] = null;
         }
      }

      return requirements.getNetRequirements().verify(linkQuals, linkMods);
   }

   // TODO: improve scoring to be less bogus and to be based on the resulting
   //       constraints (see generatePlan)
   int evaluate(Requirements requirements) {
      /*
       * If this employment of the template is not possible, return the
       * minimum score.
       */
      if (! hasSufficientNodeResources()) {
         return Integer.MIN_VALUE;
      }

      if (! meetsUserRequirements(requirements)) {
         return Integer.MIN_VALUE;
      }

      /*
       * Determine the score of this particular use of the template.
       */
      int score = Integer.MAX_VALUE;

      // lose 100 points for each adaptor
      for (int i=0; i<numNetworkNodes; i++) {
         score -= (template.getUpAdaptorsForNode(i).size() + 
                   template.getDownAdaptorsForNode(i).size()) * 100;
      }

      // lose (20 * ranking) points per data modification
      ItemList mods = template.getDataMods();
      for (int i=0; i<mods.size(); i++) {
         score -= requirements.getDataModRanking(mods.item(i))*20;
      }

      return score;
   }

// TODO: use requirements parameter to generate plan constraints (ie, if 
//       bw becomes less than X, this plan is invalid ... replan)
   void generatePlan(PlanDistro plan, Requirements requirements) {
      for (int i=0; i<numTemplateNodes; i++) {
         plan.addNode(network.getNodeID(templateNodeToNode[i]), 
                      template.getUpAdaptorsForNode(i).getItems(), 
                      Direction.up);
         plan.insertNode(network.getNodeID(templateNodeToNode[i]),
                      template.getDownAdaptorsForNode(i).getItems(),
                      Direction.down);
      }
   }
}
