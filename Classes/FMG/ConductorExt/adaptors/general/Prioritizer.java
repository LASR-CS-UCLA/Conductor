package FMG.ConductorExt.adaptors.general;

import FMG.Conductor.dataflow.*;
import FMG.ConductorExt.adaptors.tools.*;
import FMG.Conductor.util.Debug;

public class Prioritizer extends Adaptor {

   PriorityWriter priorityWriter;

   public Prioritizer(AdaptorWindow window) {
      super(window);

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
