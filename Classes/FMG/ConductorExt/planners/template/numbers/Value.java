package FMG.Conductor.extensions.planners.template.numbers;

public class Value {
   protected long longValue;
   protected double doubleValue;

   static final int TYPE_UNASSIGNED=0;
   static final int TYPE_BOOL=1;
   static final int TYPE_LONG=2;
   static final int TYPE_DOUBLE=3;

   protected int dataType = TYPE_UNASSIGNED;

   public Value (String text) {
      long multiplier = 1;

      switch (text.charAt(text.length()-1)) {
         case 'k':
         case 'K': { multiplier = 1000; break; }
         case 'm':
         case 'M': { multiplier = 1000000; break; }
         case 'g':
         case 'G': { multiplier = 1000000000; break; }
      }
      if (multiplier > 1) {
         text = text.substring(0, text.length()-1);
      }

      if (text.equals("true")) {               // boolean true specified
         longValue = 1;
         doubleValue = 1;
         dataType = TYPE_BOOL;
      } else if (text.equals("false")) {       // boolean false specified
         longValue = 0;
         doubleValue = 0;
         dataType = TYPE_BOOL;
      } else if (text.indexOf('.')!=-1) {     // double value specified
         doubleValue = Double.valueOf(text).doubleValue() * multiplier;
         longValue = (long) doubleValue;
         dataType = TYPE_DOUBLE;
      } else {                                // long value specified
         longValue = Long.parseLong(text) * multiplier;
         doubleValue = (double) longValue;
         dataType = TYPE_LONG;
      }
   }

   public Value(boolean newVal) {
      longValue = (newVal ? 1 : 0);
      doubleValue = (newVal ? 1 : 0);
      dataType = TYPE_BOOL;
   }

   public Value(long newVal) {
      longValue = newVal;
      doubleValue = (double) newVal;
      dataType = TYPE_LONG;
   }

   public Value(double newVal) {
      longValue = (long) newVal;
      doubleValue = newVal;
      dataType = TYPE_DOUBLE;
   }

   double doubleValue() {
      return doubleValue;
   }

   long longValue() {
      return longValue;
   }

   boolean booleanValue() {
      return (longValue != 0);
   }

   int dataType() {
      return dataType;
   }

   public String toString() {
      switch (dataType) {
         case TYPE_UNASSIGNED:
            return("unassigned");
         case TYPE_BOOL:
            return ((longValue != 0) ? "true" : "false");
         case TYPE_LONG:
            return ("" + longValue);
         case TYPE_DOUBLE:
            return ("" + doubleValue);
         default:
            throw new RuntimeException("This should never happen");
      }
   }
}
