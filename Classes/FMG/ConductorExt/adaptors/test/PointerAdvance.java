package FMG.ConductorExt.adaptors.test;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class PointerAdvance extends Adaptor {

   public PointerAdvance(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, this + " instantiated");
      }
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      doTest();

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL,
                             this + ": moving " + len + " bytes");
            }
            window.contract(len);
         } catch (InputClosedException e) {
            window.contract();
            window.closeOutput();
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            return;
         } catch (OutputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.closeOutput();
            return;
         } catch (PlanChangedException e) {
             window.contract();
             window.advanceSwitchPlan();
         } catch (AsyncEventException e) {
            throw new RuntimeException("Unexpected exception: " + e);
         }
      }
   }

   protected void doTest() {
      try {
         DataAccessPointer p = new DataAccessPointer();
         int len = window.expand();
         window.insertPointer(p);
IOManager.dumpAllDatapaths(System.out);
         for (int i = 0; i<len; i++) {
            p.advance(1);
         }
IOManager.dumpAllDatapaths(System.out);
         p.removeSelf();
         window.contract();
      } catch (AsyncEventException e) {
         throw new RuntimeException("Case not handled: " + e);
      }
   }
}
