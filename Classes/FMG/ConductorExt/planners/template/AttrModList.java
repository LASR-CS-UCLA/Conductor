package FMG.Conductor.extensions.planners.template;

import java.util.*;

import FMG.Conductor.extensions.planners.template.numbers.*;

class AttrModList {
   Hashtable mods = new Hashtable();

   protected class AttrMod {
      protected String name;
      protected ValueMod mod;

      protected AttrMod(String text) throws FieldFormatException {
         int equalsPos = text.indexOf('=');

         if (equalsPos == -1) {
            throw new FieldFormatException("Badly formed modifier");
         }

         try {
            Value value = new Value(text.substring(equalsPos+1, 
                                                   text.length()));

            switch (text.charAt(equalsPos-1)) {
               case '+':
                  name = text.substring(0, equalsPos-1);
                  mod = new ValueMod(value, ValueMod.FUNC_ADD);
                  break;
               case '-':
                  name = text.substring(0, equalsPos-1);
                  mod = new ValueMod(value, ValueMod.FUNC_SUB);
                  break;
               case '*':
                  name = text.substring(0, equalsPos-1);
                  mod = new ValueMod(value, ValueMod.FUNC_MULT);
                  break;
               case '/':
                  name = text.substring(0, equalsPos-1);
                  mod = new ValueMod(value, ValueMod.FUNC_ASSIGN);
                  break;
               default:
                  name = text.substring(0, equalsPos);
                  mod = new ValueMod(value, ValueMod.FUNC_ASSIGN);
            }
         } catch (NumberFormatException e) {
            throw new FieldFormatException("Bad modifier value");
         }

      }

      public String toString() {
         return name + mod;
      }
   }

   AttrModList(Hashtable source, String baseName) throws FieldFormatException {
      for (int i=0; true; i++) {
         try {
            String val = (String) source.get(baseName + i);
            if (val == null) {
               break;
            }
            AttrMod newAttrMod = new AttrMod(val);
            mods.put(newAttrMod.name, newAttrMod);
         } catch (FieldFormatException e) {
            throw new FieldFormatException("Field '" + baseName + i + "':" + e);
         }
      }
   }

   ValueMod getMod(String target) {
      AttrMod a = (AttrMod) mods.get(target);
      if (a == null) {
         return null;
      } else {
         return a.mod;
      }
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();
      Enumeration e = mods.elements();
      while (e.hasMoreElements()) {
         sb.append(e.nextElement().toString());
         if (e.hasMoreElements()) {
            sb.append(",");
         }
      }
      return sb.toString();
   }
}
