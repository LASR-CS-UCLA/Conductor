package FMG.Conductor.net;

import java.util.Vector;
import java.io.*;

/**
 * This class allows a set of addresses to be defined.  Each AddressList 
 * instance contains a list of entries.  Each entry consists of an address
 * and a mask.  The maks indicates which address bits are significant.  
 * Each entry is either positive entry (describing what's in the set) or a 
 * negative entry (describing what's outside of the set).  
 * <p>
 * The AddressList class alows an address to be tested to see if it's in or
 * out of the described set.  The address is checked against each entry
 * sequentially.  The first entry that matches determines whether the
 * address is in the set (if it's a positive entry) or out of the set (if
 * it's a negative entry).  If not match is made, the address is out of
 * the set.  This default can be altered by simply using a positive entry
 * with a 0 mask as the last entry.
 * <p>
 * An AddressList can be created from a File or by successive calls to
 * addEntry().  When a file is used, each entry is expected to be on
 * a new line.  Comments (beginging with #) and blank lines are ignored.
 * <p>
 * Each entry is a string in the fillowing format:
 * <p>
 *      <code>[!]xxx.xxx.xxx.xxx[/nn]</code>
 * <p>
 * Each xxx is an octet of the address in decimal notation.  An entry 
 * <b>without</b> the "!" indicates a positive entry (the set includes 
 * this address).  If the "!" is specified, matching addresses are not 
 * included in the set.  If trailing mask is included, nn bits are 
 * considered significant.  If the mask is omitted, the entire address is
 * significant (equivalent to specifying "/24").
 * <p>
 * Note: It doesn't matter if you use network byte order or host byte
 * order, but be consistant.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.6 $
 */
public class AddressList {

   /**
    * This class holds one entry including address and mask.  An entry
    * may be "inclusive" (matches are included in the set) or "exclusive"
    * (matches are not included in the set).
    */
   protected class Entry {

      /** The address of this entry in byte format. */
      protected byte[] address = new byte[4];

      /**
       * The mask of this entry in byte format.  Ones indicate significant 
       * bits.
       */
      protected byte[] mask = new byte[4];

      /** Is this an inclusive entry (or an exclusive one)? */
      protected boolean inclusiveEntry = true;

      /**
       * Create a new entry by parsing a string.  The string should be
       * in the format described above.
       * @param entry The string to parse to create this entry.
       * @exception java.lang.NumberFormatException If the string does not 
       *                                            coform to the expected 
       *                                            format.
       */
      protected Entry(String entry) throws NumberFormatException {

         if (entry.charAt(0) == '!') {
            entry = entry.substring(1, entry.length());
            inclusiveEntry = false;
         }

         int slashPos = entry.indexOf('/');

         String addrStr = (slashPos == -1 ? entry : 
                                            entry.substring(0, slashPos));
         String maskStr = (slashPos == -1 ? "" : 
                                            entry.substring(slashPos+1, 
                                                            entry.length()));

         for (int i=0; i<4; i++) {
            if (i < 3) {
               int nextDot = addrStr.indexOf(".");
               if (nextDot == -1) {
                  throw new NumberFormatException("Wrong number of octets");
               }
               address[i] = (byte) Integer.parseInt(addrStr.
                                                       substring(0,nextDot));
               addrStr = addrStr.substring(nextDot+1, addrStr.length());
            } else {
               address[i] = (byte) Integer.parseInt(addrStr);
            }
         }

         int maskVal = (maskStr.length()==0 ? 32 : Integer.parseInt(maskStr));
         for (int i=0; i<4; i++) {
            if (maskVal >= 8) {
               mask[i] = (byte) 255;
               maskVal -= 8;
            } else if (maskVal ==0) {
               mask[i] = 0;
            } else {
               int zeroBits = 8-maskVal;
               mask[i] = (byte) (255-(2^zeroBits)+1);
               maskVal = 0;
            }
         }
      }

      /**
       * Does the given address (in byte notation) match this entry?
       * @param target The address to test (in byte notation).
       * @return Returns true iff the significant bits (as determined by the 
       *         mask of this entry) of the entry matches those of
       *         the argument.
       */
      protected boolean isMatch(byte[] target) {
         int len = target.length;

         if (len != address.length) {
            return false;
         }

         for (int i=0; i<len; i++) {
            if ((target[i]&mask[i]) != (address[i]&mask[i])) {
               return false;
            }
         }

         return true;
      }

      /**
       * Is this an inclusive entry (one that describes addresses that are
       * in the set)?
       * @return True iff this is an inclusive entry.
       */
      protected boolean isInclusiveEntry() {
         return inclusiveEntry;
      }

      /**
       * Create a human-readable string representing this object.
       * @return A new String representing the contents of this object.
       */
      public String toString() {
         StringBuffer sb = new StringBuffer();

         sb.append(inclusiveEntry ? '+' : '-');

         for (int i=0; i<4; i++) {
            sb.append((int) address[i] & 0xFF);
            if (i < 3) {
               sb.append(".");
            }
         }

         sb.append('(');

         for (int i=0; i<4; i++) {
            sb.append((int) mask[i] & 0xFF);
            if (i < 3) {
               sb.append(".");
            }
         }

         sb.append(')');

         return sb.toString();
      }
   }

   /** 
    * The entries to be checked when isIncludedAddress() is called.  This 
    * array is populated from <code>entryVector</code> when 
    * <code>populateArray()</code> is called. 
    */
   protected Entry[] entries;

   /** The location where new entries are placed. */
   private Vector entryVector = new Vector();

   /** 
    * Create an empty AddressList object.
    */
   public AddressList() {
   }

   /**
    * Remove any comments and leading or trailing whitespace from a string.
    * Comments begin with a # and terminate at the end of the line.
    * @param s The input string.
    * @return The input string with commentds and leading and trailing 
    *         whitespace removed.
    */
   protected String removeCommentsAndWhitespace(String s) {
      // remove comments
      int commentStart = s.indexOf('#');
      if (commentStart != -1) {
         s = s.substring(0, commentStart);
      }

      // no whitespace is here
      if ((s.indexOf(' ') == -1) && (s.indexOf('\t') == -1)) {
         return s;
      }

      // remove leading and trailing whitespace
      int startPos;
      int endPos;
      for (startPos = 0; ; startPos++) {
         char c = s.charAt(startPos);
         if ((c!=' ') && (c!='\t')) {
            break;
         }
      }
      for (endPos = s.length(); ; endPos--) {
         char c = s.charAt(endPos-1);
         if ((c!=' ') && (c!='\t')) {
            break;
         }
      }
      return s.substring(startPos, endPos);
   }

   /**
    * Create an address list from a file.  Open and read the given
    * file.  The file format is described above.
    * @param f The file to read.
    */
   public AddressList(File f) throws IOException {
      BufferedReader in = new BufferedReader(new FileReader(f));
      while (true) {
         String s = in.readLine();

         if (s == null) {
            break;
         }

         s = removeCommentsAndWhitespace(s);

         if (s.length() != 0) {
            addEntry(s);
         }
      }
   }

   /**
    * Add an entry to an addresslist from the given string.  The
    * string format is given above.
    * @param s A string representing the new entry.
    * @return no return value.
    */
   public void addEntry(String s) {
      entryVector.addElement(new Entry(s));
      entries = null;
   }

   /**
    * If a new entry has been added since the last call, create a 
    * new entry array from the entry vector.  This method should
    * be called before accessing the entry array.
    * @return no return value.
    */
   private final void populateArray() {
      if (entries == null) {
         entries = new Entry[entryVector.size()];
         entryVector.copyInto(entries);
      }
   }

   /**
    * Determine if the given address is included in the set
    * described by this object.  The algorithm for determining
    * what addresses match is described above.
    * @param targetAddr The address to test.
    * @return true iff the address is included in the addresses described 
    *         by this object.
    */
   public boolean isIncludedAddress(byte[] targetAddr) {
      populateArray();

      for (int i=0; i<entries.length; i++) {
         if (entries[i].isMatch(targetAddr)) {
            return entries[i].isInclusiveEntry();
         }
      }

      // non entries are excluded (change by having 0.0.0.0/0 as last entry)
      return false;
   }

   /**
    * Generate a human-readable representation of this object.
    * @return A new string representing this object.
    */
   public String toString() {
      StringBuffer sb = new StringBuffer("AddressList[");

      populateArray();

      for (int i=0; i<entries.length; i++) {
         sb.append(entries[i].toString());
         sb.append(",");
      }

      sb.append(']');
      return sb.toString();
   }

}
