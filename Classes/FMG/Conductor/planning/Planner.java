package FMG.Conductor.planning;

import java.lang.reflect.*;

import FMG.Conductor.planning.messages.*;
import FMG.Conductor.comm.ConnID;

public abstract class Planner {

   ConnID connID = new ConnID();
   private static Constructor plannerConstructor;

   protected Planner(ConnID connID) {
      this.connID.copy(connID);
   }

   public static Planner getPlanner(ConnID connID) {
      if (plannerConstructor == null) {
         return new StaticPlanner(connID);
      } else {
         try {
            Object[] args = new Object[1];
            args[0] = connID;

            return (Planner) plannerConstructor.newInstance(args);
         } catch (Exception e) {
            throw new RuntimeException("Could not instantiate planner: " + e);
         }
      }
   }

   public static void setPlannerClass(Class plannerClass) {
      try {
         Class[] args = new Class[1];
         args[0] = ConnID.class;

         plannerConstructor = plannerClass.getConstructor(args);
      } catch (Exception e) {
         throw new RuntimeException("Could not get constructor for planner: " 
                                           + e);
      }
   }

   public abstract void addInfo(PlanningInfo pi);

   public abstract PlanDistro formulatePlan();
}
