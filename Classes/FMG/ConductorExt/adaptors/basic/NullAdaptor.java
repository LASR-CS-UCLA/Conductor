package FMG.ConductorExt.adaptors.basic;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class NullAdaptor extends Adaptor {

   public NullAdaptor(AdaptorWindow window) {
      super(window);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "New NullAdaptor instantiated");
      }
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DATA,
                             "NullAdaptor: moving " + len + " bytes");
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
}
