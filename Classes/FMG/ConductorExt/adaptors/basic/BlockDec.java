package FMG.Conductor.extensions.adaptors.basic;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class BlockDec extends Adaptor {

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   char e;
   DataAccessPointer pointer = new DataAccessPointer();

   public BlockDec(AdaptorWindow window) {
      super(window);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, "New BlockDec instantiated");

         if (Debug.getLevel(Debug.ADAPTOR) > Debug.DATA) {
            e = echochars[(instances++) % echochars.length];
         }
      }
   }

   private void doDec(int blockLen) {
      int i;
      byte[] bytes = new byte[5];

      pointer.getBytes(bytes, 0, 0, blockLen);
      for (i=0; i<blockLen; i++) {
         bytes[i]--;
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
               Debug.println(Debug.ADAPTOR, Debug.DATA, window.toString());
            }

            while (window.size() > 5) {
               doDec(5);
               window.contract(5);
            }

            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DATA, window.toString());
            }

            doDec(window.size());
            window.contract(pointer);

            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DATA, window.toString());
            }
         } catch (AsyncEventException e) {
            if (window.inputClosed() || window.outputClosed()) {
               doDec(window.size());
               pointer.removeSelf();
               window.contract();
               if (Debug.on) {
                  Debug.print(Debug.ADAPTOR, Debug.INFO,")");
               }
               window.closeOutput();
               return;
            }
            if (window.switchPlanInWindow()) {
               doDec(window.size());
               pointer.removeSelf();
               window.contract();
               window.advanceSwitchPlan();
               window.insertPointer(pointer);
            }
         }
      }
   }
}
