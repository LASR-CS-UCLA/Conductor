package FMG.ConductorExt.adaptors.pop3;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;
import FMG.ConductorExt.adaptors.ProtocolAdaptor;

/*
 * This class is a useful base class for writing Pop3 adaptors.
 * It provides useful functions and inner classes for parsing the
 * stream and communicating between request and response adpators.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.8 $      
 */
public abstract class Pop3Adaptor extends ProtocolAdaptor {

   private final static String DEFAULT_COMM_TAG_NAME = "POP3.CurrentRequest";

   private IAC iac = getStreamIAC();

   protected interface ReadOnlyRequest {
      public String getCommand();
      public int getNumArgs();
      public String getArg(int argNum);
   }

   protected class LineWithArgs extends ElementalLine {
      public LineWithArgs(DataAccessPointer startPointer)
                                             throws AsyncEventException {
         super(startPointer);
      }

      // argument numbering starts at 0
      public String getArg(int argNum) {
         return getElement(argNum + 1);
      }     

      public void replaceArg(int argNum, String newArg) {
         replaceArg(argNum, newArg.getBytes());
      }

      public void replaceArg(int argNum, byte[] newArg) {
         replaceElement(argNum + 1, newArg);
      }

      public int getNumArgs() {
         return getNumElements() - 1;
      }

   }

   public Pop3Adaptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   // change this function if you want more than one adaptor for the same 
   // pop3 stream (particularly if it's going to modify the command)
   protected String getCommTag() {
      return DEFAULT_COMM_TAG_NAME;
   }

   protected void shareRequest(ReadOnlyRequest request) {
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO, 
                       this + " Sharing request: " + request);
      }
      iac.store(getCommTag(), request);
   }

   protected ReadOnlyRequest getRequest() {
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO, 
                       this + " Getting request");
      }
      return (ReadOnlyRequest) iac.lookup(getCommTag());
   }

}
