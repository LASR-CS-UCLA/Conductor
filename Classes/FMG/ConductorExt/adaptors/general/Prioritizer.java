package FMG.ConductorExt.adaptors.general;

import FMG.Conductor.dataflow.*;
import FMG.ConductorExt.adaptors.tools.*;
import FMG.Conductor.util.Debug;

/**
 * Give a stream the highest possible priority.  Also, make lower priority
 * streams wait 10 seconds before proceeding (to see if I have more write).
 * <p>
 * This adaptor works independently of all other adaptations.  This adaptor
 * should be the last adaptor on a given node.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $      
 */

public class Prioritizer extends Adaptor {

   PriorityWriter priorityWriter;

   public Prioritizer(AdaptorWindow window, String parameter) {
      super(window, parameter);

      priorityWriter = new PriorityWriter(window, Integer.MAX_VALUE, 10000, 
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
