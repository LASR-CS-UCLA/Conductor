package FMG.Conductor.extensions.planners.template.numbers;

public class ValueMod {
   Value value;
   ModFunc func;

   private static ValueMod dummy = new ValueMod();

   public abstract class ModFunc {
      int resultType(Value modVal, Value target) {
         int type1 = modVal.dataType();
         int type2 = target.dataType();

         // return larger type
         return (type1>type2 ? type1 : type2);
      }

      abstract boolean booleanResult(Value modVal, Value target);
      abstract long longResult(Value modVal, Value target);
      abstract double doubleResult(Value modVal, Value target);
      abstract public String toString();
   }

   public static ModFunc FUNC_ASSIGN = dummy. new ModFunc() {
      boolean booleanResult(Value modVal, Value target) {
         return modVal.booleanValue();
      }

      long longResult(Value modVal, Value target) {
         return modVal.longValue();
      }

      double doubleResult(Value modVal, Value target) {
         return modVal.doubleValue();
      }

      public String toString() {
         return "=";
      }
   };

   public static ModFunc FUNC_ADD = dummy. new ModFunc() {
      boolean booleanResult(Value modVal, Value target) {
         return modVal.booleanValue() | target.booleanValue();
      }

      long longResult(Value modVal, Value target) {
         return modVal.longValue() + target.longValue();
      }

      double doubleResult(Value modVal, Value target) {
         return modVal.doubleValue() + target.doubleValue();
      }

      public String toString() {
         return "+=";
      }
   };

   public static ModFunc FUNC_SUB = dummy. new ModFunc() {
      boolean booleanResult(Value modVal, Value target) {
         return modVal.booleanValue() | target.booleanValue();
      }

      long longResult(Value modVal, Value target) {
         return target.longValue() - modVal.longValue();
      }

      double doubleResult(Value modVal, Value target) {
         return target.doubleValue() - modVal.doubleValue();
      }

      public String toString() {
         return "-=";
      }
   };

   public static ModFunc FUNC_MULT = dummy. new ModFunc() {
      boolean booleanResult(Value modVal, Value target) {
         return modVal.booleanValue() & target.booleanValue();
      }

      long longResult(Value modVal, Value target) {
         return target.longValue() * modVal.longValue();
      }

      double doubleResult(Value modVal, Value target) {
         return target.doubleValue() * modVal.doubleValue();
      }

      public String toString() {
         return "*=";
      }
   };

   public static ModFunc FUNC_DIV = dummy. new ModFunc() {
      boolean booleanResult(Value modVal, Value target) {
         return modVal.booleanValue() & target.booleanValue();
      }

      long longResult(Value modVal, Value target) {
         return target.longValue() / modVal.longValue();
      }

      double doubleResult(Value modVal, Value target) {
         return target.doubleValue() / modVal.doubleValue();
      }

      public String toString() {
         return "/=";
      }
   };

   private ValueMod() {
   }

   public ValueMod(Value value, ModFunc func) {
      this.value = value;
      this.func = func;
   }

   public int resultType(Value target) {
      return func.resultType(value, target);
   }

   public boolean booleanResult(Value target) {
      return func.booleanResult(value, target);
   }

   public long longResult(Value target) {
      return func.longResult(value, target);
   }

   public double doubleResult(Value target) {
      return func.doubleResult(value, target);
   }

   public String toString() {
      return func.toString() + value.toString();
   }
}
