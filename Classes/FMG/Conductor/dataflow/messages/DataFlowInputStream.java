package FMG.Conductor.dataflow.messages;

import java.lang.reflect.*;
import java.io.*;

import FMG.Conductor.comm.*;

public class DataFlowInputStream extends MessageInputStream {

   private static Method[] carray = makeCreatorsArray(
                               DataFlowOutputStream.recognizedMessages);

   public DataFlowInputStream(InputStream is) {
      super(is, carray);
   }
}
