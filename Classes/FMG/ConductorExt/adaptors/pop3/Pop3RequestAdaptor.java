package FMG.ConductorExt.adaptors.pop3;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

/**
 * This class has two purposes.  It provides a base class for building
 * useful adaptations on the request part of the POP3 protocol.  Also,
 * it is capable of parsing each request and providing a read-only copy
 * to subclasses of Pop3ResponseAdaptor.  
 * <p>
 * Nearly all subclasses of Pop3ResponseAdaptor requre some subclass of
 * Pop3RequestAdaptor to be present on the same node because it is
 * difficult to know, looking only a the response stream, what kind of
 * response to expect.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $      
 */
public class Pop3RequestAdaptor extends Pop3Adaptor {

   protected class Request extends LineWithArgs implements ReadOnlyRequest {
      public Request(DataAccessPointer startPointer) 
                                             throws AsyncEventException {
         super(startPointer);
      }

      public String getCommand() {
         return getElement(0);
      }

      public void replaceCommand(String newCommand) {
         replaceCommand(newCommand.getBytes());
      }

      public void replaceCommand(byte[] newCommand) {
         replaceElement(0, newCommand);
      }

      public void replaceAll(String newRequest) {
         replaceAll(newRequest.getBytes());
      }

      public void replaceAll(byte[] newRequest) {
         replaceBytes(newRequest);
      }

   }

   public Pop3RequestAdaptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   public boolean handleRequest(Request request) {
      request.cacheSelf();
      shareRequest(request);
      return true;
   }

   public void handleProtocol() {
      boolean moreAdaptation = true;
      while (moreAdaptation) {
         try {
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO, 
                             this + " Looking for request");
            }

            Request request = new Request(currentPos);

            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.MOREINFO, 
                             this + " handling request: " + request);
            }

            moreAdaptation = handleRequest(request);

            DataAccessPointer postP = request.getPostPointer();
            currentPos.removeSelf();
            postP.insertPointer(currentPos);
            postP.removeSelf();
            window.contract(currentPos);
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO, 
                             this + " forwarded request");
            }
         } catch (OutputClosedException e) {
            Debug.println(Debug.ADAPTOR, Debug.INFO,
                          this + ": output closed unexpectedly");
            return;
         } catch (InputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.contract();
            window.closeOutput();
            Debug.println(Debug.ADAPTOR, Debug.INFO, this + ": closed");
            return;
         } catch (PlanChangedException e) {
            throw new RuntimeException("Case not handled.");
         } catch (AsyncEventException e) {
             Debug.println(Debug.ADAPTOR, Debug.WARNING,
                           this + ": Got an unexpected exception");
             return;
         }
      }
   }

}
