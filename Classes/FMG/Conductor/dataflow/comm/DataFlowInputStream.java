package FMG.Conductor.dataflow.comm;

import java.lang.reflect.*;
import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;

public class DataFlowInputStream extends BasicMessageInputStream {

   private static Method[] carray = makeCreatorsArray(
                               DataFlowOutputStream.recognizedMessages);

   public DataFlowInputStream(InputStream is) {
      super(is, carray);
   }
}
