package FMG.Conductor.planning.messages;

import java.util.Hashtable;
import java.io.*;

import FMG.Conductor.comm.*;

public class PlanningOutputStream extends MessageOutputStream {
   protected static Class[] recognizedMessages = {
      PlanPathInitMessage.class,
      PlanningInfo.class,
      PlanningDone.class,
      PlanDistro.class };

   private static Hashtable table = makeIDTable(recognizedMessages);

   public PlanningOutputStream(OutputStream os) {
      super(os, table);
   }
}
