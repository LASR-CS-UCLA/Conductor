package FMG.Conductor.planning.messages;

import FMG.Conductor.comm.MessageFactory;

public class PlanningMessageFactory extends MessageFactory {

   private static PlanningMessageFactory factory;

   protected static Class[] recognizedMessages = {
      PlanPathInitMessage.class,
      PlanningInfo.class,
      PlanningDone.class,
      PlanDistro.class };

   protected PlanningMessageFactory() {
      super(recognizedMessages);
   }

   public static PlanningMessageFactory getFactory() {
      if (factory == null) {
         factory = new PlanningMessageFactory();
      }
      return factory;
   }
}
