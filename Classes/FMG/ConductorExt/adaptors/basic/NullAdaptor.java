package FMG.Conductor.extensions.adaptors.basic;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class NullAdaptor extends Adaptor {

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   char e;

   public NullAdaptor(AdaptorWindow window) {
      super(window);
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New NullAdaptor instantiated");
      }
      if (Debug.level > Debug.ADAPTOR_DATA) {
         e = echochars[(instances++) % echochars.length];
      }
   }

   public void handleFlow() {
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.print("(");
      }

      try {
         while (true) {
            try {
               int len = window.expand();
               if (Debug.level > Debug.ADAPTOR_DATA) {
                  Debug.println("NullAdaptor: moving " + len + " bytes");
                  //System.out.write(e);
                  //System.out.flush();
               }
               window.contract(len);
            } catch (AsyncEventException e) {
               if (window.inputClosed() || window.outputClosed()) {
                  if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
                     Debug.print(")");
                  }
                  window.closeOutput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  window.contract();
                  window.advanceSwitchPlan();
               }
            }
         }
      } catch (InterruptedException e) {
         throw new RuntimeException("Case not handled");
      }
   }
}
