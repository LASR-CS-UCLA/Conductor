package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.ConnID;

public class PlanningDone extends PlanningMessage {

   public PlanningDone(ConnID connID) {
      super(connID);
   }

   public PlanningDone(DataInputStream is) throws IOException {
      super(is);
   }
}
