package FMG.ConductorExt.adaptors.test;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor does nothing, but it is able to be paired with other adaptors.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 */

public class InstantFailure extends Adaptor {

   public InstantFailure(AdaptorWindow window, String parameter) {
      super(window, parameter);

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + " instantiated");
      }
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      throw new RuntimeException("Purposely failing");
   }

   public static CompositionType compositionType(String parameters) {
      if (parameters == null) {
         return CompositionType.NONE;
      } else if (parameters.equals("do")) {
         return CompositionType.PUSH;
      } else if (parameters.equals("undo")) {
         return CompositionType.POP;
      } else {
         return CompositionType.NONE;
      }
   }
}
