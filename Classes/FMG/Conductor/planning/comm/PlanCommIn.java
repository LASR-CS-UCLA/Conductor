package FMG.Conductor.planning.comm;

import java.io.*;

import FMG.Conductor.planning.*;
import FMG.Conductor.planning.messages.*;

public class PlanCommIn extends Thread {
   DataInputStream input;

   public PlanCommIn(InputStream is) {
      input = new DataInputStream(is);
   }

   public void run() {
      try {
         while (true) {
            PlanningMessage m = PlanningMessageFactory.readMessage(input);
            Path.findPath(m.pathID).handleMessage(m);
         }
      } catch (IOException e) {
         // TODO
System.out.println("Input stream going away");
      }
   }
}
