package FMG.Conductor.planning.comm;

import java.util.Hashtable;
import java.io.OutputStream;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;

public class PlanningOutputStream extends BasicMessageOutputStream {

   /* 
    * These are the default message types.  If you need others,
    * call addMessageClass() from the static initializer of your EnvMonitor 
    * class.
    */
   protected static Class[] recognizedMessages = {
      TriggerPlanning.class,
      PlanPathInit.class,
      PlanningInfo.class,
      PlanningDone.class,
      PlanDistro.class };

   private static Hashtable table = makeIDTable(recognizedMessages);

   /* should only be called before Input and Output objects are created */
   public static void addMessageClass(Class messageClass) {
      /* KLUDGE!  fix this later */
      Class[] oldMessages = recognizedMessages;
      recognizedMessages = new Class[oldMessages.length+1];
      System.arraycopy(oldMessages, 0,                              // from
                       recognizedMessages, 0, oldMessages.length);  // to
      recognizedMessages[recognizedMessages.length-1] = messageClass;
      
      addToIDTable(messageClass, table);
   }

   public PlanningOutputStream(OutputStream os) {
      super(os, table);
   }
}
