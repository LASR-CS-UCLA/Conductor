package FMG.Conductor.extensions.planners.template;

import java.util.*;

class RangeList {
   protected Range[] ranges;

   protected class Range {
      int first;
      int last;

      protected Range(String s) throws NumberFormatException {
         int dashPos = s.indexOf('-');

         if (dashPos == -1) {
            first = Integer.parseInt(s);
            last = first;
         } else {
            String s1 = s.substring(0, dashPos);
            String s2 = s.substring(dashPos+1, s.length());

            first = Integer.parseInt(s1);
            last = Integer.parseInt(s2);
         }

      }

      protected boolean isInRange(int i) {
         return ((first <= i) && (last >= i));
      }

      public String toString() {
         if (first == last) {
            return "" + first;
         } else {
            return first + "-" + last;
         }
      }
   }

   RangeList(Hashtable source, String baseName) throws FieldFormatException {
      Vector values = new Vector();
      for (int i=0; true; i++) {
         String val = (String) source.get(baseName + i);
         if (val == null) {
            break;
         }

         try {
            values.addElement(new Range(val));
         } catch (NumberFormatException e) {
            throw new FieldFormatException("Field '" + baseName + i + 
                                           "': " + e);
         }
      }

      ranges = new Range[values.size()];
      values.copyInto(ranges);
   }

   boolean isInRange(int target) {
      for (int i=0; i<ranges.length; i++) {
         if (ranges[i].isInRange(target)) {
            return true;
         }
      }
      return false;
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();

      for (int i=0; i<ranges.length; i++) {
         sb.append(ranges[i].toString());
         if (i < ranges.length - 1) {
            sb.append(',');
         }
      }
      return sb.toString();
   }
}
