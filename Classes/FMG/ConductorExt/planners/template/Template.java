package FMG.Conductor.extensions.planners.template;

import java.io.*;
import java.util.*;

class Template {

   protected class NodeInfo {
      AttrCompList nodeRequirements;
      ItemList upAdaptors;
      ItemList downAdaptors;

      protected NodeInfo(Hashtable source, int nodeNum) 
                                               throws FieldFormatException {
         String nodePrefix = "Node." + nodeNum + ".";

         upAdaptors = new ItemList(source, nodePrefix + "UpAdaptor.");
         downAdaptors = new ItemList(source, nodePrefix + "DownAdaptor.");

         nodeRequirements = new AttrCompList(source,
                                             nodePrefix + "Requirement.");
      }

      public String toString() {
         StringBuffer sb = new StringBuffer();
         sb.append("(reqs:");
         sb.append(nodeRequirements.toString());
         sb.append(";upAdaptors:");
         sb.append(upAdaptors.toString());
         sb.append(";downAdaptors:");
         sb.append(downAdaptors.toString());
         sb.append(")");
         return sb.toString();
      }
   }

   protected class LinkInfo {
      AttrModList linkMods;

      protected LinkInfo(Hashtable source, int nodeNum) 
                                                throws FieldFormatException {
         linkMods = new AttrModList(source, "Link." + nodeNum + ".Effect.");
      }

      public String toString() {
         StringBuffer sb = new StringBuffer();
         sb.append("(mods:");
         sb.append(linkMods.toString());
         sb.append(")");
         return sb.toString();
      }
   }

   String name;

   ItemList dataMods;

   RangeList protocols;

   int numNodes;

   NodeInfo[] nodeList;
   LinkInfo[] linkList;

   Template(File templateFile) throws IOException, BadTemplateException {
      name = templateFile.getName();

      Properties source = new Properties();

      source.load(new FileInputStream(templateFile));

      fixQuotedValues(source);

      try {
         protocols = new RangeList(source, "Protocol.");
      } catch (FieldFormatException e) {
         throw new BadTemplateException("Bad protocol range list: " + e);
      }

      dataMods = new ItemList(source, "DataMod.");

      try {
         String tmp = source.getProperty("NumNodes");
         if (tmp == null) {
            throw new BadTemplateException("Can't find required property " + 
                                           "NumNodes");
         }
         numNodes = Integer.parseInt(source.getProperty("NumNodes"));
      } catch (NumberFormatException e) {
         throw new BadTemplateException("Could not decipher NumNodes");
      }

      try {
         nodeList = new NodeInfo[numNodes];

         for (int i=0; i<numNodes; i++) {
            nodeList[i] = new NodeInfo(source, i);
         }

         linkList = new LinkInfo[numNodes-1];

         for (int i=0; i<numNodes-1; i++) {
            linkList[i] = new LinkInfo(source, i);
         }
      } catch (FieldFormatException e) {
         throw new BadTemplateException(e.toString());
      }
   }

   private void fixQuotedValues(Hashtable table) {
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

   boolean handlesProtocol(int prot) {
      return protocols.isInRange(prot);
   }

   ItemList getDataMods() {
      return dataMods;
   }

   AttrModList getLinkMods(int n) {
      return linkList[n].linkMods;
   }

   int getNumNodes() {
      return numNodes;
   }

   ItemList getUpAdaptorsForNode(int n) {
      return nodeList[n].upAdaptors;
   }

   ItemList getDownAdaptorsForNode(int n) {
      return nodeList[n].downAdaptors;
   }

   AttrCompList getNodeRequirements(int n) {
      return nodeList[n].nodeRequirements;
   }

   public String toString() {
      StringBuffer sb = new StringBuffer(name);
      sb.append("[prot:");
      sb.append(protocols.toString());
      sb.append(",mods:");
      sb.append(dataMods.toString());
      sb.append(",nodes:(");
      for (int i=0; i<numNodes; i++) {
          sb.append(i);
          sb.append(':');
          sb.append(nodeList[i].toString());
          if (i < numNodes-1) {
             sb.append(';');
          }
      }
      sb.append("),links:(");
      for (int i=0; i<numNodes-1; i++) {
          sb.append(i);
          sb.append(':');
          sb.append(linkList[i].toString());
          if (i < numNodes-2) {
             sb.append(';');
          }
      }
      sb.append(")]");
      return sb.toString();
   }

   String getName() {
      return name;
   }
}
