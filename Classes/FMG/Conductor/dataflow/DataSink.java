package FMG.Conductor.dataflow;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.messages.*;

/**
 * The DataSink object is deployed after a failure and sucks up all 
 * data flowing until the start of retransmission arrives.  This object
 * is required because it is otherwise possible for the input side of
 * the ConductorIO (that is upstream from the point of failure) to forward 
 * data after a RetransRequest has passed by but before the output side can 
 * set a flag that prevents such forwarding.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 */

public class DataSink extends Boundary {

   /**
    * Create a new data sink.  Notice that the parameters indicate a point in
    * the data stream immediately downstream, which never changes since we're 
    * only throwing away data.
    * @param amBetweenSegments Was the point downstream between segments?
    * @param lastSegmentID The last segment id downstream.
    */
   public DataSink(boolean amBetweenSegments, int lastSegmentID) {
      super();

      // these don't change ... they're just set to match the creator
      this.amBetweenSegments = amBetweenSegments;
      this.lastSegmentID = lastSegmentID;
   }

   /**
    * This method is called when a new object bumps into us (which happens
    * a lot, since we're a boundary).
    * @param dir The direction of the newly adjacent object.
    * @param se The handle of the newly adjacent object.
    * @return The change in the number of data objects as a result of this
    *         operation.
    */
   public int handleNewAdjacent(Direction dir, StreamElem se) {
      if (se == null) {
         return 0;
      } else if (se.isData()) {
         se.unlink();
         se.recycle();
         return handleNewAdjacent(dir, next(dir)) - 1;
      } else if (se.isBoundary()) {
         return 0;
      } else if (se instanceof RetransStart) {
         if (Debug.on) {
            Debug.println(Debug.RELIABILITY, Debug.INFO, 
                          "Data sink going away at start of retransmission");
         }
         unlink();
         return se.proceed();
      } else {
         if ((dir.isUp() && (!se.flowDir().isUp())) || 
             (dir.isDown() && (se.flowDir().isUp()))) {
            swap(dir);
            return se.proceed() + handleNewAdjacent(dir, next(dir));
         } else {
            return 0;
         }
      }
   }
}
