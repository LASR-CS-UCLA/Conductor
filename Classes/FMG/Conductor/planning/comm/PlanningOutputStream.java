package FMG.Conductor.planning.comm;

import java.util.Hashtable;
import java.io.OutputStream;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;
import FMG.Conductor.security.*;

public class PlanningOutputStream extends BasicMessageOutputStream {
   protected static Class[] recognizedMessages = {
      PlanPathInitMessage.class,
      SecPlanningInfo.class,
      PlanningDone.class,
      SecPlanDistro.class };

   private static Hashtable table = makeIDTable(recognizedMessages);

   public PlanningOutputStream(OutputStream os) {
      super(os, table);
   }
}
