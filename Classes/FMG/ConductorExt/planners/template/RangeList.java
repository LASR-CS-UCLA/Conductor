/*
 * Copyright (c) 2001 The Regents of the University of California.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 * 3. All advertising materials mentioning features or use of this software
 *    must display the following acknowledgement:
 *      This product includes software developed by the University of
 *      California, Los Angeles and its contributors.
 * 4. Neither the name of the University nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE REGENTS AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE REGENTS OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 */

package FMG.ConductorExt.planners.template;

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
