package FMG.Conductor.net;

import java.util.Vector;
import java.io.*;

/*
 * Input file format is lines of the format
 *      [!]xxx.xxx.xxx.xxx[/nn]
 *
 * A line without the "!" indicates inclusion of this address.  If trailing
 * mask is included, nn bits are considered significant.  If the mask is 
 * omitted, the entire address is significant.  If the "!" is specified, this
 * address is explicitly not included in the specified set.
 *
 * When testing a particular address, entries are processed in order.  The 
 * first match returns true if it was a positive entry and false if it was 
 * a negative entry (ie, if it begins with '!').  If no matches are found, 
 * false is returned.  To return true in the "not found" case, add
 * "0.0.0.0/0" as the last entry.
 */
public class AddressList {

   protected class Entry {
      protected byte[] address = new byte[4];
      protected byte[] mask = new byte[4];
      protected boolean inclusiveEntry = true;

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

      protected boolean isInclusiveEntry() {
         return inclusiveEntry;
      }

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

   protected Entry[] entries;

   private Vector entryVector = new Vector();

   public AddressList() {
   }

   public AddressList(File f) throws IOException {
      BufferedReader in = new BufferedReader(new FileReader(f));
      while (true) {
         String s = in.readLine();

         if (s == null) {
            break;
         }

         int commentStart = s.indexOf('#');
         if (commentStart != -1) {
            s = s.substring(0, commentStart);
         }

         if (s.length() != 0) {
            addEntry(s);
         }
      }
   }

   public void addEntry(String s) {
      entryVector.addElement(new Entry(s));
      entries = null;
   }

   private final void populateArray() {
      if (entries == null) {
         entries = new Entry[entryVector.size()];
         entryVector.copyInto(entries);
      }
   }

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
