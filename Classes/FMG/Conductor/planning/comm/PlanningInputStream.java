package FMG.Conductor.planning.comm;

import java.lang.reflect.Method;
import java.io.InputStream;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;

public class PlanningInputStream extends BasicMessageInputStream {

   private static Method[] carray;

   public static Method[] getCreatorsArray() {
      /*
       * dealy making creators array until the last moment so that
       * new message types can be added during initialization
       */
      if (carray == null) {
         carray = makeCreatorsArray(
                               PlanningOutputStream.recognizedMessages);
      }

      return carray;
   }

   public PlanningInputStream(InputStream is) {
      super(is, getCreatorsArray());
   }
}
