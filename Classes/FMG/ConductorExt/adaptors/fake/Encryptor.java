package FMG.ConductorExt.adaptors.fake;

import FMG.Conductor.dataflow.AdaptorWindow;
import FMG.ConductorExt.adaptors.NullAdaptor;

public class Encryptor extends NullAdaptor {
   public Encryptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }
}
