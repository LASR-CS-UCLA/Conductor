package FMG.ConductorExt.adaptors.basic;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class BlockInc extends Adaptor {

   DataAccessPointer pointer = new DataAccessPointer();

   public BlockInc(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, this + " instantiated");
      }
   }

   private void doInc(int blockLen) {
      int i;
      byte[] bytes = new byte[5];

      pointer.getBytes(bytes, 0, 0, blockLen);
      for (i=0; i<blockLen; i++) {
         bytes[i]++;
      }
      pointer.replaceBytes(bytes, 0, blockLen, 0, blockLen);
      pointer.advance(blockLen);
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      window.insertPointer(pointer);

      while (true) {
         try {
            window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                             this + ": " + window.toString());
            }

            while (window.size() > 5) {
               doInc(5);
               window.contract(5);
            }

            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                             this + ": " + window.toString());
            }

            doInc(window.size());
            window.contract(pointer);

            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                             this + ": " + window.toString());
            }
         } catch (AsyncEventException e) {
            if (window.inputClosed() || window.outputClosed()) {
               doInc(window.size());
               pointer.removeSelf();
               window.contract();
               if (Debug.on) {
                  Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
               }
               window.closeOutput();
               return;
            }
            if (window.switchPlanInWindow()) {
               doInc(window.size());
               pointer.removeSelf();
               window.contract();
               window.advanceSwitchPlan();
               window.insertPointer(pointer);
            }
         }
      }
   }
}
