package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;

/** 
 * The OutputJob class is a Job (ie, a recyclable thread) whose sole
 * funtion is to call <code>handleOutputStream()</code> on an IO object.
 *    
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 * 
 * @see FMG.Conductor.dataflow.comm.IO
 * @see FMG.Conductor.util.Job
 */

class OutputJob extends Job {

   /** The IO object whose output handler will be called */
   IO target;

   /**
    * Create a new OutputJob which will execute the output handler of the 
    * given IO object.
    * @param target The target IO object.
    */
   OutputJob(IO target) {
      this.target = target;
   }

   /**
    * This method implements the main life of this Job.  Basically, this
    * method just calls <code>handleOutputStream()</code> on the target
    * IO object given when the Job was created.
    * @return No return value.
    */
   public void run() {
      if (Debug.on && (Debug.level > Debug.DEBUG_AID)) {
         currentThread.setName("OutputJob(" + target + ")");
      }
      target.handleOutputStream();
   }
}
