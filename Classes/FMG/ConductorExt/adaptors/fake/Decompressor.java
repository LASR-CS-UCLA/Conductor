package FMG.Conductor.extensions.adaptors.fake;

import FMG.Conductor.dataflow.AdaptorWindow;
import FMG.Conductor.extensions.adaptors.basic.NullAdaptor;

public class Decompressor extends NullAdaptor {
   public Decompressor(AdaptorWindow window) {
      super(window);
   }
}
