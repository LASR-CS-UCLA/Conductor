package FMG.ConductorExt.adaptors.http;

import FMG.ConductorExt.adaptors.tools.PriorityWriter;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor uses the PriorityWriter utility to prioritize HTTP fetches
 * based on data size.  Smaller content is given priority over larger 
 * content.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $      
 */

public class HttpPrioritizer extends HttpResponseAdaptor {

   PriorityWriter priorityWriter;

   public HttpPrioritizer(AdaptorWindow window) {
      super(window);
      priorityWriter = new PriorityWriter(window, 0, 
                                          5000, 1000000, getNodeIAC());
   }

   protected void handleContent(int contentLength, String contentType, 
                                                   String contentEncoding) 
                                               throws AsyncEventException {
      writeHeaders();
      priorityWriter.setPriority(-contentLength);
      priorityWriter.writeData(contentLength);
   }

   public void handleFlow() {
      window.requestDownstreamBuffering(AdaptorWindow.MIN_BUFFERING);
      super.handleFlow();
   }
}
