package FMG.Conductor.extensions.planners.template.numbers;

public abstract class SumValue extends AggregateValue {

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
            if (mod == null) {
               longValue+=target.longValue();
            } else {
               longValue+=mod.longResult(target);
            }
            doubleValue = (double) longValue;
            break;
         case TYPE_DOUBLE:
            if (mod == null) {
               doubleValue+=target.doubleValue();
            } else {
               doubleValue+=mod.doubleResult(target);
            }
            longValue = (long) doubleValue;
            break;
         default:
            throw new RuntimeException("This shouldn't happen");
      }
   }
}
