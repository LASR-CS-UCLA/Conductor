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
 */
public class AddressList {

   protected class Entry {
      protected byte[] address = new byte[4];
      protected byte[] mask = new byte[4];

      protected Entry(String entry) throws NumberFormatException {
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

      public String toString() {
         StringBuffer sb = new StringBuffer();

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

   protected Entry[] positiveEntries;
   protected Entry[] negativeEntries;

   private Vector negativeVector = new Vector();
   private Vector positiveVector = new Vector();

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
      if (s.charAt(0) == '!') {
         negativeVector.addElement(new Entry(s.substring(1, s.length())));
         negativeEntries = null;
      } else {
         positiveVector.addElement(new Entry(s));
         positiveEntries = null;
      }
   }

   private void populateArrays() {
      if (negativeEntries == null) {
         negativeEntries = new Entry[negativeVector.size()];
         negativeVector.copyInto(negativeEntries);
      }
      if (positiveEntries == null) {
         positiveEntries = new Entry[positiveVector.size()];
         positiveVector.copyInto(positiveEntries);
      }
   }

   public boolean isInList(byte[] targetAddr) {
      populateArrays();

      // check for explicit negatives
      for (int i=0; i<negativeEntries.length; i++) {
         if (negativeEntries[i].isMatch(targetAddr)) {
            return false;
         }
      }

      // check for explicit positives
      for (int i=0; i<positiveEntries.length; i++) {
         if (positiveEntries[i].isMatch(targetAddr)) {
            return true;
         }
      }

      // not listed as positive
      return false;
   }

   public String toString() {
      StringBuffer sb = new StringBuffer("AddressList[");

      populateArrays();

      for (int i=0; i<positiveEntries.length; i++) {
         sb.append("+");
         sb.append(positiveEntries[i].toString());
         sb.append(",");
      }
   
      for (int i=0; i<negativeEntries.length; i++) {
         sb.append("-");
         sb.append(negativeEntries[i].toString());
         if (i != positiveEntries.length - 1) {
            sb.append(",");
         }
      }

      sb.append(']');
      return sb.toString();
   }

}
