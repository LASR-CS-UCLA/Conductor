package FMG.Conductor.planning.messages;

import java.lang.reflect.*;
import java.io.*;

import FMG.Conductor.comm.*;

public class PlanningInputStream extends MessageInputStream {

   private static Method[] carray = makeCreatorsArray(
                               PlanningOutputStream.recognizedMessages);

   public PlanningInputStream(InputStream is) {
      super(is, carray);
   }
}
