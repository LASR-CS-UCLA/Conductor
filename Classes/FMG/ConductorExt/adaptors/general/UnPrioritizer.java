package FMG.ConductorExt.adaptors.general;

import FMG.Conductor.dataflow.*;
import FMG.ConductorExt.adaptors.tools.*;
import FMG.Conductor.util.Debug;

/**
 * Give a stream the lowest possible priority.
 * <p>
 * This adaptor works independently of all other adaptations.  This adaptor
 * should be the last adaptor on a given node.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $      
 */

public class UnPrioritizer extends Adaptor {

   PriorityWriter priorityWriter;

   public UnPrioritizer(AdaptorWindow window, String parameter) {
      super(window, parameter);

      priorityWriter = new PriorityWriter(window, Integer.MIN_VALUE, 
                                          getNodeIAC());
   }

   public void handleFlow() {
      window.requestDownstreamBuffering(AdaptorWindow.MIN_BUFFERING);

      while (true) {
         try {
            priorityWriter.writeData(Integer.MAX_VALUE);
         } catch (OutputClosedException e) {
            Debug.println(Debug.ADAPTOR, Debug.INFO,
                          this + ": output closed unexpectedly");
            return;
         } catch (InputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.contract();
            window.closeOutput();
            Debug.println(Debug.ADAPTOR, Debug.INFO,
                          this +": closed");
            return;
         } catch (PlanChangedException e) {
            throw new RuntimeException("Case not handled.");
         } catch (AsyncEventException e) {
             Debug.println(Debug.ADAPTOR, Debug.WARNING,
                           this + ": Got an unexpected exception");
             return;
         }
      }
   }

}
