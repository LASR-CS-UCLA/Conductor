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
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New BlockDec instantiated");
      }
      if (Debug.level > Debug.ADAPTOR_DATA) {
         e = echochars[(instances++) % echochars.length];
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
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.print("(");
      }

      window.insertPointer(pointer);

      try {
         while (true) {
            try {
               window.expand();
               if (Debug.level > Debug.ADAPTOR_DATA) {
                  Debug.println(window.toString());
               }

               while (window.size() > 5) {
                  doDec(5);
                  window.contract(5);
               }

               if (Debug.level > Debug.ADAPTOR_DATA) {
                  Debug.println(window.toString());
               }

               doDec(window.size());
               window.contract();

               if (Debug.level > Debug.ADAPTOR_DATA) {
                  Debug.println(window.toString());
               }
            } catch (AsyncEventException e) {
               if (window.inputClosed() || window.outputClosed()) {
                  doDec(window.size());
                  window.contract();
                  if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
                     Debug.print(")");
                  }
                  window.closeOutput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  doDec(window.size());
                  window.contract();
                  pointer.removeSelf();
                  window.advanceSwitchPlan();
                  window.insertPointer(pointer);
               }
            }
         }
      } catch (InterruptedException ignore) {
         throw new RuntimeException("Case not handled");
      }
   }
}
