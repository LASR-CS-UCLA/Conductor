package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.*;

public class RootStartup extends PlanningMessage {

   static {
      type = 1;
   }

   public RootStartup(PathID pathID) {
      super(pathID);
   }
}
