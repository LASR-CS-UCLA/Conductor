package FMG.ConductorExt.adaptors.pop3;

import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;
import FMG.Conductor.util.StorageAccess;

import FMG.ConductorExt.adaptors.tools.*;

public class PriorityDetector extends Pop3ResponseAdaptor {

   protected StorageAccess storageAccess;

   protected String username;

   public PriorityDetector(AdaptorWindow window) {
      super(window);
   }

   protected void handleResponse(ReadOnlyRequest request,
                                 boolean isInitialHandshake)
                                                 throws AsyncEventException {
      // if a USER request was issued, save the username
      if (! isInitialHandshake && response.successfulResult()) {
         if (request.getCommand().equalsIgnoreCase("USER")) {
            setUsername(request.getArg(0));
         } else if (request.getCommand().equalsIgnoreCase("PASS")) {
            setPassword(request.getArg(0));
         }
      }

      super.handleResponse(request, isInitialHandshake);
   }

   protected void setUsername(String username) {
      this.username = username;
   }

   protected void setPassword(String password) {
      storageAccess = new StorageAccess(username, password, 
                                        "POP_Prefs");

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + ": Files will be saved in " + 
                       storageAccess.baseDir());
      }

      // get access to user prefs and create a set of regex objects
//      RegEx[] = 

      // get access to the local mailbox and determine priority level

      // forward priority level to prioritizer
         // how?
   }
}
