package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.*;

public class PathRequest extends PlanningMessage {

   public InetAddress source;
   public InetAddress targetAddr;
   public int targetPort;
   public InetAddress prevNode;

   static {
      type = 2;
   }

   public PathRequest(PathID pathID, InetAddress source, InetAddress 
                      targetAddr, int targetPort,  InetAddress prevNode) {
      super(pathID);
      this.targetAddr = targetAddr;
      this.targetPort = targetPort;
      this.source = source;
      this.prevNode = prevNode;
   }

   public PathRequest(DataInputStream is) throws IOException {
      super(is);
      targetAddr = readInetAddress(is);
      targetPort = is.readInt();
      source = readInetAddress(is);
      prevNode = readInetAddress(is);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      writeInetAddress(os, targetAddr);
      os.writeInt(targetPort);
      writeInetAddress(os, source);
      writeInetAddress(os, prevNode);
   }
}
