package FMG.ConductorExt.adaptors.basic;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class Inc extends Adaptor {

   DataAccessPointer pointer = new DataAccessPointer();

   public Inc(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, this + " instantiated");
      }
   }

   void processWindow(int len) {
      for (int i = 0; i < len ; i++) {
         pointer.replaceByte(i, (byte) (pointer.getByte(i) + 1));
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
               Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                             this + ": moving " + len + " bytes");
            }
            processWindow(len);
            window.contract(pointer);
         } catch (ClosureException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }

            pointer.removeSelf();

            if (! window.outputClosed()) {
               window.contract();
            }
            window.closeOutput();
            return;
         } catch (PlanChangedException e) {
            processWindow(window.size());
            pointer.removeSelf();
            window.advanceSwitchPlan();
            window.insertPointer(pointer);
         } catch (RollbackOccurredException e) {
            Debug.println(this + " Rollback occurred.");
            window.insertPointer(pointer);
            if (window.size()!=0) {
               processWindow(window.size());
            }
         } catch (AsyncEventException e) {
            throw new RuntimeException("Unexpected exception: " + e);
         }
      }
   }

   public static CompositionType compositionType(String parameters) {
      if (parameters.equals("do")) {
         return CompositionType.PUSH;
      } else if (parameters.equals("undo")) {
         return CompositionType.POP;
      } else {
         return CompositionType.NONE;
      }
   }
}
