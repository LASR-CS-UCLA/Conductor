package FMG.ConductorExt.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor does nothing.  It simply passes the stream along.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 */

public class NullAdaptor extends Adaptor {

   public NullAdaptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + " instantiated");
      }
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL,
                             this + ": moving " + len + " bytes");
            }
            window.contract(len);
         } catch (InputClosedException e) {
            window.contract();
            window.closeOutput();
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            return;
         } catch (OutputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.closeOutput();
            return;
         } catch (PlanChangedException e) {
             window.contract();
             window.advanceSwitchPlan();
         } catch (RollbackOccurredException e) {
             Debug.println(this + " Rollback occurred.");
             window.contract();
         } catch (AsyncEventException e) {
            throw new RuntimeException("Unexpected exception: " + e);
         }
      }
   }
}
