package FMG.Conductor.extensions.planners.template.numbers;

public abstract class AverageValue extends SumValue {

   int numNumbers = 0;

   void includeValue(Value target, ValueMod mod) {
      super.includeValue(target, mod);
      numNumbers++;
   }

   double doubleValue() {
      return doubleValue/numNumbers;
   }

   long longValue() {
      return longValue/numNumbers;
   }
}
