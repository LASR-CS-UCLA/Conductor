package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PathRequest extends PlanningMessage {

   private static Recycler recycler = new Recycler(PathRequest.class);

   public NodeID sourceAddr = new NodeID();
   public int sourcePort;
   public NodeID targetAddr = new NodeID();
   public int targetPort;
   public NodeID prevNode = new NodeID();

   public static PathRequest getNewMessage(ConnID connID, 
                                           NodeID sourceAddr, int sourcePort, 
                                           NodeID targetAddr, int targetPort,
                                           NodeID prevNode) {
      PathRequest m = (PathRequest) recycler.getOne();
      m.initMessage(connID, sourceAddr, sourcePort, 
                            targetAddr, targetPort, prevNode);
      return m;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return PathRequest.getNewMessage(is);
   }

   public int getMessageID() {
      return -1;
   }

   public static PathRequest getNewMessage(DataInputStream is) 
                                                      throws IOException {
      PathRequest m = (PathRequest) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   protected void initMessage(ConnID connID, NodeID sourceAddr, int sourcePort, 
                                             NodeID targetAddr, int targetPort,
                                             NodeID prevNode) {
      initMessage(connID);
      this.targetAddr.copy(targetAddr);
      this.targetPort = targetPort;
      this.sourceAddr.copy(sourceAddr);
      this.sourcePort = sourcePort;
      this.prevNode.copy(prevNode);
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);
      targetAddr.readSelf(is);
      targetPort = is.readInt();
      sourceAddr.readSelf(is);
      sourcePort = is.readInt();
      prevNode.readSelf(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      targetAddr.writeSelf(os);
      os.writeInt(targetPort);
      sourceAddr.writeSelf(os);
      os.writeInt(sourcePort);
      prevNode.writeSelf(os);
   }

   public String toString() {
      return "PathRequest[" + sourceAddr + "(" + sourcePort + "), " + 
                              targetAddr + "(" + targetPort + "), " + 
                              prevNode + "]";
   }
}
