package FMG.ConductorExt.adaptors.test;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

import java.util.Random;

/**
 * This adaptor does nothing.  It passes the stream along and fails with
 * a random probability.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class RandomFailure extends Adaptor {

   private Random rand = new Random(System.currentTimeMillis());

   private double stdDevs = 2.5;

   public RandomFailure(AdaptorWindow window, String parameter) {
      super(window, parameter);

      if (parameter != null) {
         try {
            stdDevs = Double.parseDouble(parameter);
         } catch (NumberFormatException e) {}
      }

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + " instantiated");
      }
   }

   protected boolean shouldFail() {
      double n = rand.nextGaussian();
      return ((n > stdDevs) || (n < - stdDevs));
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL,
                             this + ": moving " + len + " bytes");
            }

            if (shouldFail()) {
               int preFailBytes = (int) (len * rand.nextFloat());
               if (Debug.on) {
                  Debug.println(Debug.ADAPTOR, Debug.INFO,
                                this + ": purposely failing");
                  Debug.println(Debug.ADAPTOR, Debug.INFO,
                                this + ": transmitting " + preFailBytes + 
                                " bytes before failure");
               }
               window.contract(preFailBytes);

               throw new RuntimeException("Test failure");
            }

            window.contract(len);
         } catch (InputClosedException e) {
            window.contract();
            window.closeOutput();
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            return;
         } catch (OutputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.closeOutput();
            return;
         } catch (PlanChangedException e) {
             window.contract();
             window.advanceSwitchPlan();
         } catch (RollbackOccurredException e) {
            Debug.println(this + " Rolling back.");
            window.contract();
         } catch (AsyncEventException e) {
            throw new RuntimeException("Unexpected exception: " + e);
         }
      }
   }
}
