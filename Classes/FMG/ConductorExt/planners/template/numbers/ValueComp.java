package FMG.Conductor.extensions.planners.template.numbers;

public class ValueComp {
   protected Value value;
   protected CompFunc comparison;

   protected Class aggregatorClass;

   private static ValueComp dummy = new ValueComp();

   public abstract class CompFunc {
      abstract boolean test(boolean x1, boolean x2);
      abstract boolean test(long x1, long x2);
      abstract boolean test(double x1, double x2);
      public abstract String toString();
   }

   public static CompFunc CMP_EQ = dummy. new CompFunc() {
      boolean test(boolean x1, boolean x2) { return (x1 == x2); }
      boolean test(long x1, long x2) { return (x1 == x2); }
      boolean test(double x1, double x2) { return (x1 == x2); }
      public String toString() { return "=="; }
   };

   public static CompFunc CMP_NEQ = dummy. new CompFunc() {
      boolean test(boolean x1, boolean x2) { return (x1 != x2); };
      boolean test(long x1, long x2) { return (x1 != x2); }
      boolean test(double x1, double x2) { return (x1 != x2); }
      public String toString() { return "!="; }
   };

   public static CompFunc CMP_GT = dummy. new CompFunc() {
      boolean test(boolean x1, boolean x2) { return x2; }
      boolean test(long x1, long x2) { return (x2 > x1); }
      boolean test(double x1, double x2) { return (x2 > x1); }
      public String toString() { return ">"; }
   };

   public static CompFunc CMP_GE = dummy. new CompFunc() {
      boolean test(boolean x1, boolean x2) { return (x2 | !x1); }
      boolean test(long x1, long x2) { return (x2 >= x1); }
      boolean test(double x1, double x2) { return (x2 >= x1); }
      public String toString() { return ">="; }
   };

   public static CompFunc CMP_LT = dummy. new CompFunc() {
      boolean test(boolean x1, boolean x2) { return x2; }
      boolean test(long x1, long x2) { return (x2 < x1); }
      boolean test(double x1, double x2) { return (x2 < x1); }
      public String toString() { return "<"; }
   };

   public static CompFunc CMP_LE = dummy. new CompFunc() {
      boolean test(boolean x1, boolean x2) { return (x1 | !x2); }
      boolean test(long x1, long x2) { return (x2 <= x1); }
      boolean test(double x1, double x2) { return (x2 <= x1); }
      public String toString() { return "<="; }
   };

   private ValueComp() { }

   public ValueComp(Value value, CompFunc comparison) {
      this(value, comparison, null);
   }

   public ValueComp(Value value, CompFunc comparison, Class aggregatorClass) {
      this.value = value;
      this.comparison = comparison;
      this.aggregatorClass = aggregatorClass;
   }

   public boolean test(Value target) {
      return test(target, null);
   }

   public boolean test(Value[] targets, ValueMod[] mods) {
      if (aggregatorClass == null) {
         throw new RuntimeException("This shouldn't happen");
      }

      try {
         AggregateValue aggValue = (AggregateValue) 
                                          aggregatorClass.newInstance();

         for (int i=0; i<targets.length; i++) {
            if (targets[i] == null) {
               return false;
            }
            aggValue.includeValue(targets[i], mods[i]);
         }

         return test(aggValue);

      } catch (InstantiationException e) {
         throw new RuntimeException("This shouldn't happen");
      } catch (IllegalAccessException e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }

   public boolean test(Value target, ValueMod mod) {
      if (target == null) {
         return false;
      }

      int type1 = value.dataType();
      int type2;
      if (mod != null) {
         type2 = mod.resultType(target);
      } else {
         type2 = target.dataType();
      }
// Should I type based on the comparison value type?
      int compareType = (type1 > type2 ? type1 : type2);

      switch (compareType) {
         case Value.TYPE_BOOL:
            if (mod != null) {
               return comparison.test(value.booleanValue(), 
                                      mod.booleanResult(target));
            } else {
               return comparison.test(value.booleanValue(), 
                                      target.booleanValue());
            }
         case Value.TYPE_LONG:
            if (mod != null) {
               return comparison.test(value.longValue(), 
                                      mod.longResult(target));
            } else {
               return comparison.test(value.longValue(), target.longValue());
            }
         case Value.TYPE_DOUBLE:
            if (mod != null) {
               return comparison.test(value.doubleValue(), 
                                      mod.doubleResult(target));
            } else {
               return comparison.test(value.doubleValue(), 
                                      target.doubleValue());
            }
         default:
            throw new RuntimeException("This should't happen");
      }
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();
      sb.append(comparison.toString());
      sb.append(value.toString());
      if (aggregatorClass != null) {
         sb.append('{');
         sb.append(aggregatorClass.toString());
         sb.append('}');
      }
      return sb.toString();
   }

}
