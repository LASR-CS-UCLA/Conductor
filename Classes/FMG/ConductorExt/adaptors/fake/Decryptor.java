package FMG.ConductorExt.adaptors.fake;

import FMG.Conductor.dataflow.AdaptorWindow;
import FMG.ConductorExt.adaptors.NullAdaptor;

public class Decryptor extends NullAdaptor {
   public Decryptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }
}
