package FMG.Conductor.extensions.planners.template.numbers;

public class MaxValue extends AggregateValue {

   private boolean valueSet = false;

   void includeValue(Value target, ValueMod mod) {
      int incomingType;

      if (mod == null) {
         incomingType = target.dataType();
      } else {
         incomingType = mod.resultType(target);
      }

      if (incomingType > dataType) {
         dataType = incomingType;
      }

      switch (dataType) {
         case TYPE_BOOL:
         case TYPE_LONG:
            long newLongValue;
            if (mod == null) {
               newLongValue=target.longValue();
            } else {
               newLongValue=mod.longResult(target);
            }
            if ((! valueSet) || (newLongValue > longValue)) {
               longValue = newLongValue;
               doubleValue = (double) longValue;
               valueSet = true;
            }
            break;
         case TYPE_DOUBLE:
            double newDoubleValue;
            if (mod == null) {
               newDoubleValue=target.doubleValue();
            } else {
               newDoubleValue=mod.doubleResult(target);
            }
            if ((! valueSet) || (newDoubleValue > doubleValue)) {
               doubleValue = newDoubleValue;
               longValue = (long) doubleValue;
               valueSet = true;
            }
            break;
         default:
            throw new RuntimeException("This shouldn't happen");
      }
   }
}
