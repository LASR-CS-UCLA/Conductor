package FMG.Conductor.planning.messages;

import java.io.*;
import java.util.Vector;
import java.util.Enumeration;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;

public class PlanDistro extends PlanningMessage {

   public static final int MAX_ADAPTORS = 10;

   private static int messageID = -1;
   
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return PlanDistro.getNewMessage(is);
   }
   
   public class NodePlan {
      NodeID node = new NodeID();
      int numAdaptors = 0;
      String[] adaptors = new String[MAX_ADAPTORS];

      NodePlan(NodeID node, String[] adaptors) {
         this.node.copy(node);

         if (adaptors == null) {
            numAdaptors = 0;
            return;
         }

         numAdaptors = adaptors.length;

         if (numAdaptors > MAX_ADAPTORS) {
            throw new RuntimeException("Too many adaptors");
         }

         for (int i=0; i<numAdaptors; i++) {
            this.adaptors[i] = adaptors[i];
         }
      }

      NodePlan(DataInputStream is) throws IOException {
         node = new NodeID(is);
         numAdaptors = is.readInt();
         for (int i = 0; i < numAdaptors; i++) {
            adaptors[i] = is.readUTF();
         }
      }

      public void writeSelf(DataOutputStream os) throws IOException {
         node.writeSelf(os);
         os.writeInt(numAdaptors);
         for (int i = 0; i < numAdaptors; i++) {
            os.writeUTF(adaptors[i]);
         }
      }

      public String toString() {
         StringBuffer s = new StringBuffer(node + "{");
         for (int i=0; i<numAdaptors; i++) {
            s.append(adaptors[i]);
            if (i < (numAdaptors-1)) {
               s.append(',');
            }
         }
         s.append('}');
         return s.toString();
      }

   }

   protected Vector upNodes = new Vector();
   protected Vector downNodes = new Vector();
   public int version;

   private static Recycler recycler = new Recycler(PlanDistro.class);

   NodeID localhost = NodeID.getNewLocalID();

   public static PlanDistro getNewMessage(ConnID connID, int version) {
      PlanDistro m = (PlanDistro) recycler.getOne();
      m.initMessage(connID);
      m.version = version;
      return m;
   }

   public static PlanDistro getNewMessage(DataInputStream is) 
                                                     throws IOException {
      PlanDistro m = (PlanDistro) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);

      int num = is.readInt();
      for (int i=0; i<num; i++) {
         upNodes.addElement(new NodePlan(is));
      }

      num = is.readInt();
      for (int i=0; i<num; i++) {
         downNodes.addElement(new NodePlan(is));
      }

      version = is.readInt();
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);

      int num = upNodes.size();
      os.writeInt(num);
      for (int i=0; i<num; i++) {
         ((NodePlan) upNodes.elementAt(i)).writeSelf(os);
      }

      num = downNodes.size();
      os.writeInt(num);
      for (int i=0; i<num; i++) {
         ((NodePlan) downNodes.elementAt(i)).writeSelf(os);
      }

      os.writeInt(version);
   }

   public void addNode(NodeID node, String[] adaptors, Direction direction) {
      if (direction.isUp()) {
         upNodes.addElement(new NodePlan(node, adaptors));
      } else {
         downNodes.addElement(new NodePlan(node, adaptors));
      }
   }

   public void insertNode(NodeID node, String[] adaptors, 
                          Direction direction) {
      if (direction.isUp()) {
         upNodes.insertElementAt(new NodePlan(node, adaptors), 0);
      } else {
         downNodes.insertElementAt(new NodePlan(node, adaptors), 0);
      }
   }

   public NodeID getNextNode(Direction direction) {
      Vector nodes;

      if (direction.isUp()) {
         nodes = upNodes;
      } else {
         nodes = downNodes;
      }

      int num = nodes.size();
      for (int i=0; i<(num - 1); i++) {
         if (((NodePlan) nodes.elementAt(i)).node.equals(localhost)) {
            return ((NodePlan) nodes.elementAt(i+1)).node;
         }
      }

      return null;
   }

   public String[] getLocalAdaptors(Direction direction) {
      Vector nodes;

      if (direction.isUp()) {
         nodes = upNodes;
      } else {
         nodes = downNodes;
      }

      int num = nodes.size();
      for (int i=0; i<num; i++) {
         if (((NodePlan) nodes.elementAt(i)).node.equals(localhost)) {
            return ((NodePlan) nodes.elementAt(i)).adaptors;
         }
      }

      return null;
   }

   public String toString() {
      int num = upNodes.size();
      StringBuffer s = new StringBuffer("PlanDistro(up:");

      for (int i=0; i<num; i++) {
         s.append((NodePlan) upNodes.elementAt(i));

         if (i<(num-1)) {
            s.append(", ");
         }
      }

      s.append(";down:");
      num = downNodes.size();
      for (int i=0; i<num; i++) {
         s.append((NodePlan) downNodes.elementAt(i));

         if (i<(num-1)) {
            s.append(", ");
         }
      }

      s.append(")");
      return s.toString();
   }

   public void recycling() {
      super.recycling();
      upNodes.removeAllElements();
      downNodes.removeAllElements();
   }
}
