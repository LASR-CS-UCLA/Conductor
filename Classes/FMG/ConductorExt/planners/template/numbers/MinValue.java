package FMG.Conductor.extensions.planners.template.numbers;

public abstract class MinValue extends AggregateValue {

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
            if (newLongValue < longValue) {
               longValue = newLongValue;
               doubleValue = (double) longValue;
            }
            break;
         case TYPE_DOUBLE:
            double newDoubleValue;
            if (mod == null) {
               newDoubleValue=target.doubleValue();
            } else {
               newDoubleValue=mod.doubleResult(target);
            }
            if (newDoubleValue < doubleValue) {
               doubleValue = newDoubleValue;
               longValue = (long) doubleValue;
            }
            break;
         default:
            throw new RuntimeException("This shouldn't happen");
      }
   }
}
