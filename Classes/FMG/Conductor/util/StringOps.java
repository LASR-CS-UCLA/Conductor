package FMG.Conductor.util;

import java.util.*;

/**
 * The StringOps class provides some basic routines for string manipulation
 * that are not provided by the String class.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */

public abstract class StringOps {

   /**
    * Break a string into whitespace delimited tokens.
    * @param s The string to tokenize.
    * @return An array of strings that are the tokens from the input string. 
    */ 
   public static String[] tokenizeString(String s) { 
      if (s == null) {
         return null;
      }

      StringTokenizer st = new StringTokenizer(s," \t\n\r", false);
      String[] tokens = new String[st.countTokens()];
      int i = 0;
 
      while (st.hasMoreTokens()) {
         tokens[i++] = st.nextToken();
      }
      
      return tokens;
   }

   /**
    * Perform substring substitutions in a string.
    * @param s The string to operation on.
    * @param oldSubStr The substring to be replaced.
    * @param newSubStr The substring to replace oldSubStr with.
    * @return A new String object with all instances of oldSubStr replaced
    * by newSubStr.
    */   
   public static String replace(String s, String oldSubStr, String newSubStr) {
      if (s == null) {
         return null;
      }

      int index = s.indexOf(oldSubStr);
                               
      if (index == -1) {       
         return s;
      } else {
         String updated = s.substring(0, index) + newSubStr +
                          s.substring(index + oldSubStr.length(), s.length());
         // call recursively in case oldSubStr occurs more than once
         return replace(updated, oldSubStr, newSubStr);
      }
   }  

}
