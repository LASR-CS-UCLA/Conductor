package FMG.Conductor.util;

import java.util.Properties;

/**
 * This class slightly extends the standard Properties class, allowing
 * a default property set to be added or changed after the constructor 
 * is run.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 */

public class ExtProperties extends Properties {

   /**
    * The default constructor.
    */
   public ExtProperties() {
      super();
   }

   /**
    * A constructor that allows the default property set to be defined.
    */
   public ExtProperties(Properties defaults) {
      super(defaults);
   }

   /**
    * Set or reset the default property set after the fact.
    * @param defaults A property set to use as the defaults for this one.
    * @return No return value.
    */
   public void setDefaults(Properties defaults) {
      this.defaults = defaults;
   }
}
