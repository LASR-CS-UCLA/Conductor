package FMG.ConductorExt.adaptors.http;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;
import FMG.ConductorExt.adaptors.ProtocolAdaptor;

/**
 * This class provides a useful base class for adaptors that operate
 * on HTTP streams.  It provides functions for dealing with the headers
 * and hooks for subclasses that understand the difference between the
 * upstream and downstream flow.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.15 $      
 */

public abstract class HttpAdaptor extends ProtocolAdaptor {

   protected Line firstLine;

   protected Header header = new Header();

   public HttpAdaptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected abstract DataAccessPointer readFirstLine(
             DataAccessPointer endOfPrevious) throws AsyncEventException;

   // currentPos now points the the spot after the last \n or \r\n
   protected void readHeaders() throws AsyncEventException {
      DataAccessPointer endOfPrevious = new DataAccessPointer();
      currentPos.insertPointer(endOfPrevious);

      try {
         endOfPrevious = readFirstLine(endOfPrevious);

         header.readHeader(endOfPrevious);
      } catch (AsyncEventException e) {
         endOfPrevious.removeSelf();
         if (firstLine != null) {
            firstLine.getPostPointer().removeSelf();
         }
         throw e;
      }

      // success!  move currentPos
      currentPos.removeSelf();
      header.getPostPointer().insertPointer(currentPos);
   }

   // remember the values of all the headers so when we write them out,
   // we'll still know the values
   protected void rememberHeaders() {
      firstLine.cacheSelf();
      header.cacheSelf();
   }

   protected void writeHeaders() {
      // how much do we need to contract?
      int len = window.getPosition(header.getPostPointer());

      // pull up the firstLine pointers
      firstLine.getPrePointer().removeSelf();
      firstLine.getPostPointer().removeSelf();

      // pull up all heaer pointers
      header.removeSelf();

      // write out the header
      window.contract(len);
   }

}
