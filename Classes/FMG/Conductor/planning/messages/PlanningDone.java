package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.*;

public class PlanningDone extends PlanningMessage {

   public PlanningDone(PathID pathID) {
      super(pathID);
   }

   public PlanningDone(DataInputStream is) throws IOException {
      super(is);
   }
}
