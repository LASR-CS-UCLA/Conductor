package FMG.Conductor.extensions.adaptors.http;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

public class HttpGifReducer extends HttpResponseAdaptor {

   public HttpGifReducer(AdaptorWindow window) {
      super(window);
   }

   public void handleFlow() {
      Debug.println(Debug.ADAPTOR, Debug.INFO, 
                    "HttpGifReducer: reading headers");
      try {
      readHeaders();
      rememberHeaders();
      writeHeaders();
      } catch (AsyncEventException e) {
         throw new RuntimeException("Case not handled");
      }

      Debug.println(Debug.ADAPTOR, Debug.INFO, 
                    "HttpGifReducer: handling content");
      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DATA,
                             "NullAdaptor: moving " + len + " bytes");
            }
            window.contract(len);
         } catch (AsyncEventException e) {
            if (window.inputClosed() || window.outputClosed()) {
               if (Debug.on) {
                  Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
               }
               window.closeOutput();
               Debug.println(Debug.ADAPTOR, Debug.INFO, 
                             "HttpGifReducer: closed");
               return;
            }
            if (window.switchPlanInWindow()) {
                window.contract();
                window.advanceSwitchPlan();
            }
         }
      }
   }
}
