package FMG.Conductor.extensions.planners.template.numbers;

public abstract class AggregateValue extends Value {

   public AggregateValue() {
      super(0);
   }

   void includeValue(Value newValue) {
      includeValue(newValue, null);
   }

   abstract void includeValue(Value newValue, ValueMod mod);
}
