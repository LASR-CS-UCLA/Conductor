package FMG.ConductorExt.adaptors.http;

import FMG.ConductorExt.adaptors.tools.PriorityWriter;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor uses the PriorityWriter utility to prioritize HTTP fetches
 * based on data size.  Smaller content is given priority over larger 
 * content.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.8 $      
 */

public class HttpPrioritizer extends HttpResponseAdaptor {

   PriorityWriter priorityWriter;

   public HttpPrioritizer(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected void handleContent(int contentLength, String contentType, 
                                                   String contentEncoding) 
                                               throws AsyncEventException {
      // figure the length including headers
      int totalLen = contentLength + 
                       window.getPosition(header.getPostPointer());

      // remove header pointers
      firstLine.getPrePointer().removeSelf();
      firstLine.getPostPointer().removeSelf();
      header.removeSelf();

      // write the data at the correct priority level
      priorityWriter.setPriority(-totalLen);
      priorityWriter.writeData(totalLen);
   }

   public void handleFlow() {
      priorityWriter = new PriorityWriter(window, 0, 
                                          5000, 1000000, getNodeIAC());
      window.requestDownstreamBuffering(AdaptorWindow.MIN_BUFFERING);
      super.handleFlow();
   }
}
