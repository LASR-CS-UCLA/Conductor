package FMG.Conductor.dataflow.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class NullAdaptor extends Adaptor {

   static int instances = 0;
   static byte echochars[] = { '.', ',', ';', ':', '|'};

   byte e;

   public NullAdaptor(AdaptorWindow window) {
      super(window);
      e = echochars[(instances++) % echochars.length];
   }

   public void handleFlow() {
      Debug.print(1, "(");
      try {
         while (true) {
            try {
               int len = window.expand();
System.out.println("NullAdaptor: moving " + len + " bytes");
//System.out.write(e);
//System.out.flush();
               window.contract(len);
            } catch (InterruptedException e) { }
         }
      } catch (AsyncEventException e) {
         Debug.print(1, ")");
//         try {
//            window.closeOutput();
//         } catch (AsyncEventException ignore) {}
      }
   }
}
