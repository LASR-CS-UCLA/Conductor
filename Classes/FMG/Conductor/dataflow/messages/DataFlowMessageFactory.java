package FMG.Conductor.dataflow.messages;

import FMG.Conductor.comm.MessageFactory;

public class DataFlowMessageFactory extends MessageFactory {

   private static DataFlowMessageFactory factory = 
                                    new DataFlowMessageFactory();

   protected static Class[] recognizedMessages = {
      DataFlowInit.class,
      RawData.class };

   protected DataFlowMessageFactory() {
      super();
   }

   public static DataFlowMessageFactory getFactory() {
      return factory;
   }
}
