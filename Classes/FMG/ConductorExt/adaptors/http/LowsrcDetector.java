package FMG.ConductorExt.adaptors.http;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

/**
 * This adaptor looks for HTTP requests that have been mangled by the 
 * LowsrcEnabler and unmangles them.  It also notifies a LowsrcEnabler
 * running on the same node (for this stream) that the results of this
 * request should be adapted.
 * <p>
 * Typically this adaptor is run on the same node as a LowsrcEnabler.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $      
 */

public class LowsrcDetector extends HttpRequestAdaptor {

   static final String LOW_SRC_SUFFIX = LowsrcEnabler.LOW_SRC_SUFFIX;

   static final String COMM_TAG = "LowsrcImage";
   static final String TRUE = "true";
   static final String FALSE = "false";

   protected IAC iac;

   public LowsrcDetector(AdaptorWindow window, String parameter) {
      super(window, parameter);
      iac = getStreamIAC();
   }

   public void handleRequest(String url) {
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + "Got URL request: " + url);
      }

      if (url.endsWith(LOW_SRC_SUFFIX)) {
         url = url.substring(0, url.length() - LOW_SRC_SUFFIX.length());
         if (Debug.on) {
            Debug.println(Debug.ADAPTOR, Debug.INFO, 
                          this + "Switched URL to: " + url);
         }

         requestLine.replaceTarget(url);

         iac.store(COMM_TAG, TRUE, true);
      } else {
         iac.store(COMM_TAG, FALSE, true);
      }

      writeHeaders();
   }
}
