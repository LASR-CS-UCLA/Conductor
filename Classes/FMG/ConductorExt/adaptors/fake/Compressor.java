package FMG.ConductorExt.adaptors.fake;

import FMG.Conductor.dataflow.AdaptorWindow;
import FMG.ConductorExt.adaptors.NullAdaptor;

public class Compressor extends NullAdaptor {
   public Compressor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }
}
