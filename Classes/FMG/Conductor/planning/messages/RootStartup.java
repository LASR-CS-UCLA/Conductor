package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.planning.*;

public class RootStartup extends PlanningMessage {

   public RootStartup(PathID pathID) {
      super(pathID);
   }
}
