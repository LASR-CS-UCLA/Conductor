package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.*;

public class PlanningInfo extends PlanningMessage {

   public InetAddress node;

   static {
      type = 4;
   }

   public PlanningInfo(PathID pathID, InetAddress addr) {
      super(pathID);
      node = addr;
   }

   public PlanningInfo(DataInputStream is) throws IOException {
      super(is);
      node = readInetAddress(is);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      writeInetAddress(os, node);
   }
}
