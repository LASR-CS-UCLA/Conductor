package FMG.ConductorExt.adaptors.pop3;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public class Pop3ResponseAdaptor extends Pop3Adaptor {

   private static final byte[] OK_RESULT = "+OK".getBytes();
   private static final byte[] ERR_RESULT = "-ERR".getBytes();

   private static final String[] multiLineCommands = { "LIST", "TOP" };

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

   protected boolean isMultiLineCommand(String command) {
      for (int i = 0; i < multiLineCommands.length; i++) {
         if (command.equalsIgnoreCase(multiLineCommands[i])) {
            return true;
         }
      }
      return false;
   }


   // "content" length
   protected int handleResponse(Response result) throws AsyncEventException {
      if (result.successfulResult() && 
          isMultiLineCommand(getRequestCommand())) {
         MultiLine data = new MultiLine(result.getPostPointer());
         int len = data.length();
         data.getPostPointer().removeSelf();
         return len;
      } else {
         return 0;
      }
   }

   protected void handleProtocol() {
      while (true) {
         try {
            Response response = new Response(currentPos);

            int contentLen = handleResponse(response);

            currentPos.removeSelf();
            DataAccessPointer postP = response.getPostPointer();
            postP.insertPointer(currentPos);
            postP.removeSelf();
            currentPos.advance(contentLen);
            window.contract(currentPos);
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
