package FMG.Conductor.planning.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.planning.messages.*;

public class PlanCommIn extends Thread {
   PlanningInputStream input;

   public PlanCommIn(InputStream is) {
      input = new PlanningInputStream(is);
   }

   public void run() {
      try {
         while (true) {
            PlanningMessage m = (PlanningMessage) input.readMessage();
            Path.findPath(m.connID).handleMessage(m);
         }
      } catch (IOException e) {
         // TODO
System.out.println("Input stream going away");
      }
   }
}
