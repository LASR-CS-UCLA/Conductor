package FMG.Conductor.extensions.adaptors.basic;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class BlockInc extends Adaptor {

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   char e;
   DataAccessPointer pointer = new DataAccessPointer();

   public BlockInc(AdaptorWindow window) {
      super(window);
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New BlockInc instantiated");
      }
      if (Debug.level > Debug.ADAPTOR_DATA) {
         e = echochars[(instances++) % echochars.length];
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
                  doInc(5);
                  window.contract(5);
               }

               if (Debug.level > Debug.ADAPTOR_DATA) {
                  Debug.println(window.toString());
               }

               doInc(window.size());
               window.contract();

               if (Debug.level > Debug.ADAPTOR_DATA) {
                  Debug.println(window.toString());
               }
            } catch (AsyncEventException e) {
               if (window.inputClosed() || window.outputClosed()) {
                  doInc(window.size());
                  window.contract();
                  if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
                     Debug.print(")");
                  }
                  window.closeOutput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  doInc(window.size());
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
