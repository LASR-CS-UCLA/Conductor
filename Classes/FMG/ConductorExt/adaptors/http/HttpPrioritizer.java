package FMG.ConductorExt.adaptors.http;

import FMG.ConductorExt.adaptors.tools.PriorityWriter;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor uses the PriorityWriter utility to prioritize HTTP fetches
 * based on data size.  Smaller content is given priority over larger 
 * content.
 * <p>
 * Options to this adaptor take the form <code>[delay [size-margin]]</code>
 * where <code>delay</code> is the amount of time to wait before allowing 
 * lower-priority traffic to flow after higher priority traffic has stopped,
 * and <code>size-margin</code> is the size difference that must be present
 * before the delay will occur.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.9 $      
 */

public class HttpPrioritizer extends HttpResponseAdaptor {

   private static final long DEFAULT_DELAY = 5000;
   private static final int DEFAULT_MARGIN = 1000000;

   private long delay = DEFAULT_DELAY;

   private int margin = DEFAULT_MARGIN;

   PriorityWriter priorityWriter;

   public HttpPrioritizer(AdaptorWindow window, String parameter) {
      super(window, parameter);

      if (parameter != null) {
         int spacePos = parameter.indexOf(' ');
         if (spacePos == -1) {  // only one param?
            delay = Long.parseLong(parameter);
         } else {               // more than one param
            delay = Long.parseLong(parameter.substring(0, spacePos));
            margin = Integer.parseInt(parameter.substring(spacePos+1, 
                                                          parameter.length()));
         }
      }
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
                                          delay, margin, getNodeIAC());
      window.requestDownstreamBuffering(AdaptorWindow.MIN_BUFFERING);
      super.handleFlow();
   }
}
