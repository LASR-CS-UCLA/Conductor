package FMG.ConductorExt.adaptors.fake;

import FMG.Conductor.dataflow.AdaptorWindow;
import FMG.ConductorExt.adaptors.NullAdaptor;

public class Decompressor extends NullAdaptor {
   public Decompressor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }
}
