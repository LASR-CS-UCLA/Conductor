package FMG.Conductor.planning.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.planning.messages.*;

public class PlanCommIn extends Thread {
   DataInputStream input;
   PlanningMessageFactory factory = PlanningMessageFactory.getFactory();

   public PlanCommIn(InputStream is) {
      input = new DataInputStream(is);
   }

   public void run() {
      try {
         while (true) {
            PlanningMessage m = (PlanningMessage) factory.readMessage(input);
            Path.findPath(m.connID).handleMessage(m);
         }
      } catch (IOException e) {
         // TODO
System.out.println("Input stream going away");
      }
   }
}
