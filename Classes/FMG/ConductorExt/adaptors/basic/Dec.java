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
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "New Dec adaptor instantiated");

         if (Debug.getLevel(Debug.ADAPTOR) > Debug.DATA) {
            e = echochars[(instances++) % echochars.length];
         }
      }
   }

   void processWindow(int len) {
      for (int i = 0; i < len ; i++) {
         pointer.replaceByte(i, (byte) (pointer.getByte(i) - 1));
      }
      pointer.advance(len);
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      window.insertPointer(pointer);

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DATA, 
                             "Dec: moving " + len + " bytes");
            }
            processWindow(len);
            window.contract(pointer);
         } catch (AsyncEventException e) {
            if (window.inputClosed() || window.outputClosed()) {
               if (Debug.on) {
                  Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
               }
               pointer.removeSelf();
               window.contract();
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
   }
}
