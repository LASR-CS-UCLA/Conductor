package FMG.Conductor.planning.messages;

import FMG.Conductor.comm.MessageFactory;

public class PlanningMessageFactory extends MessageFactory {

   private static PlanningMessageFactory factory = 
                                    new PlanningMessageFactory();

   protected static Class[] recognizedMessages = {
      PlanPathInitMessage.class,
      PlanningInfo.class,
      PlanningDone.class,
      PlanDistro.class };

   protected PlanningMessageFactory() {
      super();
   }

   public static PlanningMessageFactory getFactory() {
      return factory;
   }
}
