package FMG.ConductorExt.adaptors.pop3;

import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

public class Prioritizer extends Pop3ResponseAdaptor {

   public static final int DEFAULT_PRIORITY = 0;

   public Prioritizer(AdaptorWindow window) {
      super(window);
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
               preResponsePointer.removeSelf();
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
