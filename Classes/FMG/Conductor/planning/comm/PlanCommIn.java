package FMG.Conductor.planning.comm;

import java.io.*;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.planning.messages.*;

public class PlanCommIn extends Job {
   PlanningInputStream input;

   protected PlanCommIn(InputStream is) {
      input = new PlanningInputStream(is);
   }

   public static void createAndStart(InputStream is) {
      ThreadRecycler.startNewJob(new PlanCommIn(is), Thread.MIN_PRIORITY + 1);
   }

   public void run() {
      try {
         while (true) {
            PlanningMessage m = (PlanningMessage) input.readMessage();
            Path.findPath(m.connID).handleMessage(m);
         }
      } catch (IOException e) {
         // TODO
         if (Debug.level > Debug.PATH_CLOSED) {
            Debug.println("PlanCommIn stream going away");
         }
      }
   }
}
