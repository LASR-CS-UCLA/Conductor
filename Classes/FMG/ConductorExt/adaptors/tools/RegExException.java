package FMG.ConductorExt.adaptors.tools;

/*
 * An exception that can be thrown by RegEx.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $      
 */

public class RegExException extends Exception {
   public RegExException() {
   }

   public RegExException(String description) {
      super(description);
   }
}
