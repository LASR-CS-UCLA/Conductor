package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.ConnID;

public class PlanPathInitMessage extends PlanningMessage {

   public InetAddress nextNode;

   public PlanPathInitMessage(ConnID connID, InetAddress addr) {
      super(connID);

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
