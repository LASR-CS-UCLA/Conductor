package FMG.ConductorExt.adaptors.fake;

import FMG.Conductor.dataflow.AdaptorWindow;
import FMG.ConductorExt.adaptors.NullAdaptor;

public class Filter extends NullAdaptor {
   public Filter(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }
}
