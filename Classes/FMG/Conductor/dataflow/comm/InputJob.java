package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;

/**
 * The InputJob class is a Job (ie, a recyclable thread) whose sole
 * funtion is to call <code>handleInputStream()</code> on an IO object.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 *
 * @see FMG.Conductor.dataflow.comm.IO
 * @see FMG.Conductor.util.Job
 */

class InputJob extends Job {

   /** The IO object whose input handler will be called */
   IO target;

   /**
    * Create a new InputJob which will execute the input handler of the given
    * IO object.
    * @param target The target IO object.
    */
   InputJob(IO target) {
      this.target = target;
   }

   /**
    * This method implements the main life of this Job.  Basically, this 
    * method just calls <code>handleInputStream()</code> on the target
    * IO object given when the Job was created.
    * @return No return value.
    */
   public void run() {
      if (Debug.on && (Debug.level > Debug.DEBUG_AID)) {
         currentThread.setName("InputJob(" + target + ")");
      }
      target.handleInputStream();
   }
}
