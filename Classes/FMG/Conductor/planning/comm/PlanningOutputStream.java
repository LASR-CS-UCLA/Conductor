package FMG.Conductor.planning.comm;

import java.util.Hashtable;
import java.io.OutputStream;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;

public class PlanningOutputStream extends BasicMessageOutputStream {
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
