package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.*;

public class PlanPathInitMessage extends PlanningMessage {

   public InetAddress nextNode;

   static {
      type = 3;
   }

   public PlanPathInitMessage(PathID pathID, InetAddress addr) {
      super(pathID);
      nextNode = addr;
   }

   public PlanPathInitMessage(DataInputStream is) throws IOException {
      super(is);
      nextNode = readInetAddress(is);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      writeInetAddress(os, nextNode);
   }
}
