package FMG.Conductor.extensions.adaptors.basic;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class Dec extends Adaptor {

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   char e;
   DataAccessPointer pointer = new DataAccessPointer();

   public Dec(AdaptorWindow window) {
      super(window);
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New Dec adaptor instantiated");
      }
      if (Debug.level > Debug.ADAPTOR_DATA) {
         e = echochars[(instances++) % echochars.length];
      }
   }

   void processWindow(int len) {
      for (int i = 0; i < len ; i++) {
         pointer.replaceByte(i, (byte) (pointer.getByte(i) - 1));
      }
      pointer.advance(len);
   }

   public void handleFlow() {
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.print("(");
      }

      window.insertPointer(pointer);

      try {
         while (true) {
            try {
               int len = window.expand();
               if (Debug.level > Debug.ADAPTOR_DATA) {
                  Debug.println("Dec: moving " + len + " bytes");
                  //System.out.write(e);
                  //System.out.flush();
               }
               processWindow(len);
               window.contract();
            } catch (AsyncEventException e) {
               if (window.inputClosed() || window.outputClosed()) {
                  if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
                     Debug.print(")");
                  }
                  window.closeOutput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  processWindow(window.size());
                  pointer.removeSelf();
                  window.advanceSwitchPlan();
                  window.insertPointer(pointer);
               }
            }
         }
      } catch (InterruptedException e) {
         throw new RuntimeException("Case not handled");
      }
   }
}
