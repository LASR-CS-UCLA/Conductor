package FMG.Conductor.planning.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.planning.messages.*;

public class PlanCommIn extends Thread {
   PlanningInputStream input;

   protected PlanCommIn(InputStream is) {
      input = new PlanningInputStream(is);
   }

   public static void createAndStart(InputStream is) {
      PlanCommIn pci = new PlanCommIn(is);
//      pci.setPriority(NORM_PRIORITY - 1);
      pci.setPriority(MIN_PRIORITY + 1);
      pci.start();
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
