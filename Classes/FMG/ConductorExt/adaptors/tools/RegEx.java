package FMG.ConductorExt.adaptors.tools;

/*
 * This class provides access to the native regular expression functions.
 * Each RegEx instance holds one regular expression that can then be tested
 * against target strings.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $      
 */

public class RegEx {
   protected int pregP;

   {
      System.loadLibrary("condext");
   }

   public RegEx(String regex) throws RegExException {
      pregP = doRegComp(regex);
   }

   public boolean match(String target) throws RegExException {
      return doRegExec(pregP, target);
   }

   protected native int doRegComp(String regex);
   protected native boolean doRegExec(int pregP, String target);
   protected native void freeMem(int pregP);

   public void finalize() {
      freeMem(pregP);
   }

   public static void main(String[] args) {
      try {
         RegEx regex = new RegEx(args[0]);
         for (int i = 1; i < args.length; i++) {
            if (regex.match(args[i])) {
               System.out.println("Match");
            } else {
               System.out.println("No match");
            }
         }
      } catch (RegExException e) {
         System.out.println("Error: " + e);
      }
   }
}
