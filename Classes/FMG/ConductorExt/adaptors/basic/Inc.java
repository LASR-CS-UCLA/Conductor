package FMG.Conductor.dataflow.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class Inc extends Adaptor {

   static int instances = 0;
   static byte echochars[] = { '.', ',', ';', ':', '|'};

   byte e;

   public Inc(AdaptorWindow window) {
      super(window);
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New Inc adaptor instantiated");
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
                  Debug.println("Inc: moving " + len + " bytes");
                  //System.out.write(e);
                  //System.out.flush();
               }
               for (int i = 0; i < len ; i++) {
                  window.replaceByte(i, (byte) (window.getByte(i) + 1));
               }
               window.contract(len);
            } catch (InterruptedException e) { }
         }
      } catch (AsyncEventException e) {
         if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
            Debug.print(")");
         }
         window.closeOutput();
      }
   }
}
