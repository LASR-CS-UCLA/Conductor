package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.ConnID;

public class RootStartup extends PlanningMessage {

   public RootStartup(ConnID connID) {
      super(connID);
   }
}
