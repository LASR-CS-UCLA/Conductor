package FMG.Conductor.planning.comm;

import java.lang.reflect.Method;
import java.io.InputStream;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;

public class PlanningInputStream extends BasicMessageInputStream {

   private static Method[] carray = makeCreatorsArray(
                               PlanningOutputStream.recognizedMessages);

   public PlanningInputStream(InputStream is) {
      super(is, carray);
   }
}
