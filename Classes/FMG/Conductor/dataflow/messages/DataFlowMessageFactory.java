package FMG.Conductor.dataflow.messages;

import FMG.Conductor.comm.MessageFactory;

public class DataFlowMessageFactory extends MessageFactory {

   private static DataFlowMessageFactory factory;

   protected static Class[] recognizedMessages = {
      DataFlowInit.class,
      RawData.class,
      DataFlowClose.class };

   protected DataFlowMessageFactory() {
      super(recognizedMessages);
   }

   public static DataFlowMessageFactory getFactory() {
      if (factory == null) {
         factory = new DataFlowMessageFactory();
      }
      return factory;
   }
}
