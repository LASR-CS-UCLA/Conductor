package FMG.Conductor.extensions.planners.template;

import java.util.*;

import FMG.Conductor.extensions.planners.template.numbers.Value;

class AttributeList {
   Hashtable attrs = new Hashtable();

   protected class Attribute {
      protected String name;
      protected Value value;

      protected Attribute(String text) throws FieldFormatException {
         try {
            int equalsPos = text.indexOf('=');

            if (equalsPos == -1) {
               name = text;
               value = new Value(true);
            } else {
               name = text.substring(0, equalsPos);
               value = new Value(text.substring(equalsPos+1, text.length()));
            }
         } catch (NumberFormatException e) {
            throw new FieldFormatException("Bad attribute value");
         }
      }

      public String toString() {
         return name + "=" + value;
      }
   }

   AttributeList(Hashtable source, String baseName) 
                                               throws FieldFormatException {
      for (int i=0; true; i++) {
         String val = (String) source.get(baseName + i);

         if (val == null) {
            break;
         }

         try {
            Attribute newAttr = new Attribute(val);
            attrs.put(newAttr.name, newAttr);
         } catch (FieldFormatException e) {
            throw new FieldFormatException("Bad attribute '" + baseName + i + 
                                           "': " + e);
         }
      }
   }

   Value getValue(String target) {
      Attribute a = (Attribute) attrs.get(target);
      if (a == null) {
         return null;
      } else {
         return a.value;
      }
   }

   int size() {
      return attrs.size();
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();
      Enumeration e = attrs.elements();
      while (e.hasMoreElements()) {
         sb.append(e.nextElement().toString());
         if (e.hasMoreElements()) {
            sb.append(",");
         }
      }
      return sb.toString();
   }
}
