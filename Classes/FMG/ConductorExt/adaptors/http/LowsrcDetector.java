package FMG.ConductorExt.adaptors.http;

import FMG.Conductor.dataflow.*;

public class LowsrcDetector extends HttpRequestAdaptor {

   static final String LOW_SRC_SUFFIX = LowsrcEnabler.LOW_SRC_SUFFIX;

   static final String COMM_TAG = "LowsrcImage";
   static final String TRUE = "true";
   static final String FALSE = "false";

   protected IAC iac;

   public LowsrcDetector(AdaptorWindow window) {
      super(window);
      iac = getStreamIAC();
   }

   public void handleRequest(String url) {
System.out.println("Got URL request: " + url);
      if (url.endsWith(LOW_SRC_SUFFIX)) {
         url = url.substring(0, url.length() - LOW_SRC_SUFFIX.length());
System.out.println("Switched to: " + url);
         requestLine.replaceTarget(url);

         iac.store(COMM_TAG, TRUE, true);
      } else {
         iac.store(COMM_TAG, FALSE, true);
      }

      writeHeaders();
   }
}
