package FMG.ConductorExt.adaptors.http;

import FMG.ConductorExt.adaptors.tools.PriorityWriter;
import FMG.Conductor.dataflow.*;

public class HttpPrioritizer extends HttpResponseAdaptor {

   PriorityWriter priorityWriter;

   public HttpPrioritizer(AdaptorWindow window) {
      super(window);
      priorityWriter = new PriorityWriter(window, 0, getNodeIAC());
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
