package FMG.ConductorExt.adaptors.general;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor provides rot-n encryption.  It should be used in pairs where
 * the the first adaptor receives a + argument and the second receives a -
 * argument.  Arguments take the form +num and -num, where num is a value
 * from 0 to 255 to add to or subtract from each byte in the stream.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */

public class RotNCrypt extends Adaptor {

   DataAccessPointer pointer = new DataAccessPointer();

   boolean add;
   byte offset;

   public RotNCrypt(AdaptorWindow window, String parameter) {
      super(window, parameter);

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, this + " instantiated");
      }

      if (parameter == null) {
         throw new RuntimeException(this + " requires a parameter");
      }

      if (parameter.charAt(0) == '+') {
         add = true;
         offset = (byte) Integer.parseInt(parameter.substring(1));
      } else if (parameter.charAt(0) == '-') {
         add = false;
         offset = (byte) Integer.parseInt(parameter.substring(1));
      } else {
         throw new RuntimeException(this + " invalid parameter: " + 
                                           parameter);
      }
   }

   void processWindow(int len) {
      for (int i = 0; i < len ; i++) {
         if (add) {
            pointer.replaceByte(i, (byte) (pointer.getByte(i) + offset));
         } else {
            pointer.replaceByte(i, (byte) (pointer.getByte(i) - offset));
         }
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
      if (parameters.charAt(0) == '+') {
         return CompositionType.PUSH;
      } else if (parameters.charAt(0) == '-') {
         return CompositionType.POP;
      } else {
         return CompositionType.NONE;
      }
   }
}
