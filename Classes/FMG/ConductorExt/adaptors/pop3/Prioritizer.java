package FMG.ConductorExt.adaptors.pop3;

import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

/**
 * This adaptor prioritizes a POP3 stream based on the priority reported by
 * the PriorityDetector adaptor.
 * <p>
 * This adaptor should be deployed downstream of a PriorityDetector adaptor.
 * <p>
 * This adaptor assumes that some sort of Pop3RequestAdaptor is present
 * on the same node to decipher the request, so we know what type of response 
 * to expect.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $      
 */
public class Prioritizer extends Pop3ResponseAdaptor {

   public static final int DEFAULT_PRIORITY = 0;

   public Prioritizer(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected boolean handleResponse(ReadOnlyRequest request,
                                     boolean isInitialHandshake)
                                                 throws AsyncEventException {
      // if a PASS request was issued, check for a priority level
      if (! isInitialHandshake && response.successfulResult()) {
         if (request.getCommand().equalsIgnoreCase("PASS")) {
            int numArgs = response.getNumArgs();

System.out.println("password response: " + response);
            if (response.getArg(numArgs - 2).equals("priority")) {
               int priority = DEFAULT_PRIORITY;
               try {
                  priority = Integer.parseInt(response.getArg(numArgs - 1));
               } catch (NumberFormatException ignore) {}

               response.replaceArg(numArgs - 1, "");
               response.replaceArg(numArgs - 2, "");

System.out.println("Setting the priority to " + priority);

               // set up the priority and handle the rest of the stream 
               writeResponse();
               window.requestDownstreamBuffering(AdaptorWindow.MIN_BUFFERING);
               PriorityWriter priorityWriter = 
                      new PriorityWriter(window, priority, getNodeIAC());
               while(true) {
                  priorityWriter.writeData(Integer.MAX_VALUE);
               }
            }
         }
      }

      return super.handleResponse(request, isInitialHandshake);
   }

}
