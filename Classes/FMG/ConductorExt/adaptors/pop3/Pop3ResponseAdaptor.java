package FMG.ConductorExt.adaptors.pop3;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public class Pop3ResponseAdaptor extends Pop3Adaptor {

   private static final byte[] OK_RESULT = "+OK".getBytes();
   private static final byte[] ERR_RESULT = "-ERR".getBytes();

   protected class Response extends LineWithArgs {
      Response(DataAccessPointer startPointer) 
                                             throws AsyncEventException {
         super(startPointer);
      }

      boolean successfulResult() {
         byte firstByte = preP.getByte(0);
         if (firstByte == OK_RESULT[0]) {
            return true;
         } else if (firstByte == ERR_RESULT[0]) {
            return false;
         } else {
            throw new RuntimeException("This shouldn't happen");
         }
      }

      void setSuccessfulResult() {
         replaceElement(0, OK_RESULT);
      }

      void setErrorResult() {
         replaceElement(0, ERR_RESULT);
      }
   }

   protected class MultiLine extends Line {
      public MultiLine(DataAccessPointer startPointer) 
                                             throws AsyncEventException {
         super(startPointer);
      }

      // returns distance moved
      protected int findEndOfLine(DataAccessPointer p)
                                               throws AsyncEventException {
         int bytesSoFar = 0;

         while (true) {
            int lineLen = super.findEndOfLine(p);

            if ((lineLen == 3) && (preP.getByte(bytesSoFar) == '.')) {
               return bytesSoFar + lineLen;
            }

            bytesSoFar += lineLen;
         }
      }

   }

   public Pop3ResponseAdaptor(AdaptorWindow window) {
      super(window);
   }

   protected boolean hasMultiLineResponse(ReadOnlyRequest request) {
      String command = request.getCommand();
      int numArgs = request.getNumArgs();

      return (command.equalsIgnoreCase("TOP") ||
              command.equalsIgnoreCase("RETR") || 
              ((numArgs == 0) && (command.equalsIgnoreCase("LIST") || 
                                  command.equalsIgnoreCase("VIDL"))
             ));
   }


   // "content" length
   protected int handleResponse(Response result, boolean isInitialHandshake) 
                                                 throws AsyncEventException {
      if ((!isInitialHandshake) && 
          result.successfulResult() && 
          hasMultiLineResponse(getRequest())) {
         MultiLine data = new MultiLine(result.getPostPointer());
         int len = data.length();
         data.getPostPointer().removeSelf();
         return len;
      } else {
         return 0;
      }
   }

   protected void handleProtocol() {
      boolean isInitialHandshake = true;
      while (true) {
         try {
System.out.println(this + " Looking for response");
            Response response = new Response(currentPos);
System.out.println(this + " got response: " + response);

            int contentLen = handleResponse(response, isInitialHandshake);

            currentPos.removeSelf();
            DataAccessPointer postP = response.getPostPointer();
            postP.insertPointer(currentPos);
            postP.removeSelf();
            currentPos.advance(contentLen);
            window.contract(currentPos);
System.out.println(this + " forwarding response");
            isInitialHandshake = false;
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
