package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.ConnID;

public class PlanningInfo extends PlanningMessage {

   public InetAddress node;

   public PlanningInfo(ConnID connID, InetAddress addr) {
      super(connID);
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
