package FMG.ConductorExt.adaptors.http;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

/**
 * This adaptor determines the URL that has been specified in a request and
 * stores it into the stream IAC for use by other adaptors.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class URLIdentifier extends HttpRequestAdaptor {

   public static final String COMM_TAG = "CurrentURL";

   protected IAC iac;

   public URLIdentifier(AdaptorWindow window, String parameter) {
      super(window, parameter);
      iac = getStreamIAC();
   }

   public void handleRequest(String path) {
      String hostname = header.getHeaderValue("Host");

      String url = hostname + path;

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + ": Identified url " + url);
      }

      iac.store(COMM_TAG, url, true);

      writeHeaders();
   }
}
