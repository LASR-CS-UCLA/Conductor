package FMG.Conductor.dataflow;

import FMG.Conductor.util.Direction;
import FMG.Conductor.dataflow.messages.DataFragment;

/**
 * The Boundary class provides a StreamElement that blocks other
 * StreamElments from moving past.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.14 $
 */

public abstract class Boundary extends Pointer {

   /** Is this boundary in between two distinct segments? */
   protected boolean amBetweenSegments = true;

   /** The ID of the last complete segment to pass by. */
   protected int lastSegmentID = -1;

   /**
    * Create a new boundary object.
    */
   protected Boundary() {
   }

   /**
    * Record the segmentation of the given data fragment.  This method should
    * be called when the given data fragment is passing by.  This boundary
    * wants to remember the ID of the last full segment that passed and whether
    * the last fragment that passwd was the end of a segment.
    * @param df The data fragment in question.
    * @return No return value.
    */
   protected final void recordSegmentation(DataFragment df) {
      amBetweenSegments = df.isEndOfSegment();
      if (amBetweenSegments) {
         lastSegmentID = df.segmentID();
      }
   }

   protected final void eraseSegmentation() {
      amBetweenSegments = true;
      lastSegmentID = -1;
   }

   /**
    * Is this boundary in between two segments?  In other words, a fragment
    * ending the segment was the last thing to pass by.
    * @return True if this boundary is between distinct segments, false 
    *         otherwise.
    */
   public boolean isBetweenSegments() {
      return amBetweenSegments;
   }

   /**
    * What was the id of the last complete segment to pass?
    * @return The id of the last complete segment that passed this boundary.
    */
   public int lastSegmentID() {
      return lastSegmentID;
   }

   /**
    * Determine if this is a boundary.
    * @return Always return true.
    */
   public boolean isBoundary() {
      return true;
   }

   /**
    * Determine the flow direction of this object.
    * @return Alwasy returns <code>Direction.up</code>.
    */
   public Direction flowDir() {
      return Direction.up;
   }

}
