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
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR_OPEN_CLOSE, 
                       "New NullAdaptor instantiated");

         if (Debug.level > Debug.ADAPTOR_DATA) {
            e = echochars[(instances++) % echochars.length];
         }
      }
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR_OPEN_CLOSE, "(");
      }

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR_DATA,
                             "NullAdaptor: moving " + len + " bytes");
            }
            window.contract(len);
         } catch (AsyncEventException e) {
            if (window.inputClosed() || window.outputClosed()) {
               if (Debug.on) {
                  Debug.print(Debug.ADAPTOR_OPEN_CLOSE, ")");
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
   }
}
