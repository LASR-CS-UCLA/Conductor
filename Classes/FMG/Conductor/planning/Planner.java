package FMG.Conductor.planning;

import java.lang.reflect.*;

import FMG.Conductor.util.Debug;
import FMG.Conductor.Conductor;
import FMG.Conductor.planning.messages.*;
import FMG.Conductor.comm.*;

/**
 * The abstract Planner class is a template and support structure for
 * implementing plug-in planner objects in Conductor.  A planner class
 * is expected to be a subclass of Planner and to implement at least the 
 * following methods:
 * <ul>
 * <li>The <code>addInfo()</code> method should accept PlanningInfo objects 
 *     (or subclasses) describing the conditions at individual nodes along 
 *     the data path.
 * <li>The <code>formulatePlan()</code> method should generate a plan after
 *     all planning information has been received.
 * <li>A constructor should be provided that takes a connection id as an
 *     argument.
 * </ul>
 * Note that a given planner may be asked to participate in several rounds
 * of re-planning for a given connection.
 * <p>
 * The actual planning class used by the system is determined by the property
 * <i>PlannerClass</i> in the Conductor properties file.  This property 
 * should contain a fully qualified class name.  The default planner
 * class is StaticPlanner.  A new planner, of the
 * type specified, can be generated for a particular connection by
 * calling <code>createPlanner()</code>.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.11 $
 *
 * @see FMG.Conductor.planning.StaticPlanner
 */

public abstract class Planner {

   /** The id of the connection that this planner is planning for */
   ConnID connID = new ConnID();

   /** The constructor to use when creating new planners */
   private static Constructor plannerConstructor;

   /**
    * The initilization of this class determines which class has been
    * selected for use and records the appropriate constructor.
    */
   static {
      String plannerName = Conductor.getProperty("PlannerClass");
      if (plannerName == null) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("Using default planner");
         }
         setPlannerClass(StaticPlanner.class);
      } else {
         try {
            setPlannerClass(Class.forName(plannerName)); 
         } catch (Exception e) {
            System.out.println("Failure loading planner");
            e.printStackTrace();
            System.exit(1);
         }
      }
   }

   /**
    * Create a new planner for a given connection.
    * @param connID The ID of the connection this planner is associated with.
    */
   protected Planner(ConnID connID) {
      this.connID.copy(connID);
   }

   /**
    * Create a new planner of the class that was determined at startup.
    * The class-specific constructor will be called here.
    * @param connID The id of the connection that needs a new planner.
    * @return A new planner object for this connection.
    */
   public static Planner createPlanner(ConnID connID, 
                                       NodeID sourceAddr, int sourcePort, 
                                       NodeID destAddr, int destPort) {
      if (plannerConstructor == null) {
         return new StaticPlanner(connID, sourceAddr, sourcePort, 
                                          destAddr, destPort);
      } else {
         try {
            Object[] args = new Object[5];
            args[0] = connID;
            args[1] = sourceAddr;
            args[2] = new Integer(sourcePort);
            args[3] = destAddr;
            args[4] = new Integer(destPort);

            return (Planner) plannerConstructor.newInstance(args);
         } catch (Exception e) {
            throw new RuntimeException("Could not instantiate planner: " + e);
         }
      }
   }

   /**
    * Set the class to use when creating planners.  This method is only
    * called by the static initializer once it has determined the class
    * that the user has selected.  From that, we can determine the
    * constructor that should be used to create such a planner and
    * record it for future use.
    * @param plannerClass An object representing the class we want 
    *                     to use for planning.
    * @return No return value.
    */
   private static void setPlannerClass(Class plannerClass) {
      try {
         Class[] args = new Class[5];
         args[0] = ConnID.class;
         args[1] = NodeID.class;
         args[2] = int.class;
         args[3] = NodeID.class;
         args[4] = int.class;

         plannerConstructor = plannerClass.getConstructor(args);
      } catch (Exception e) {
         throw new RuntimeException("Could not get constructor for planner: " 
                                           + e);
      }
   }

   /**
    * This method is called by the Path object when it receives information
    * about a node during the information gathering process.  This method
    * will be called once for each node along the path.  If a custom 
    * environmental monitor is being used, the passed object may be a
    * subclass of Planning Info.  This allows the construction of planners
    * that work together with particular environment monitors.
    * @param pi The planning information for one node along the path.
    * @see FMG.Conductor.monitor.EnvMonitor
    */
   public abstract void addInfo(PlanningInfo pi);

   /**
    * This method is called by the Path object once all planning
    * information has been received.  The planner should generate and
    * return a plan based on the preceeding calls to <code>addInfo()</code>.
    * @return A PlanDistro object containing our new plan.
    */
   public abstract PlanDistro formulatePlan();
}
