package FMG.ConductorExt.adaptors.pop3;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;
import FMG.ConductorExt.adaptors.ProtocolAdaptor;

public abstract class Pop3Adaptor extends ProtocolAdaptor {

   private final static String DEFAULT_COMM_TAG_NAME = "POP3.CurrentCommand";

   private IAC iac = getStreamIAC();

   protected class LineWithArgs extends ElementalLine {
      public LineWithArgs(DataAccessPointer startPointer)
                                             throws AsyncEventException {
         super(startPointer);
      }

      // argument numbering starts at 0
      String getArg(int argNum) {
         return getElement(argNum + 1);
      }     

      void replaceArg(int argNum, String newArg) {
         replaceArg(argNum, newArg.getBytes());
      }

      void replaceArg(int argNum, byte[] newArg) {
         replaceElement(argNum + 1, newArg);
      }

      int getNumArgs() {
         return getNumElements() - 1;
      }

   }

   public Pop3Adaptor(AdaptorWindow window) {
      super(window);
   }

   protected String getCommandTag() {
      return DEFAULT_COMM_TAG_NAME;
   }

   protected void setRequestCommand(String command) {
      iac.store(getCommandTag(), command);
   }

   protected String getRequestCommand() {
      return (String) iac.lookup(getCommandTag());
   }

}
