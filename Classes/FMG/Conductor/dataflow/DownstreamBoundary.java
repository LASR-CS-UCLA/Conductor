package FMG.Conductor.dataflow;

import FMG.Conductor.util.Direction;
import FMG.Conductor.util.IntP;
import FMG.Conductor.dataflow.messages.DataFragment;

/**
 * The DownstreamBoundary is intended to be one of a pair of boundaries that
 * constists of an UpstreamBoundary and a DownstreamBoundary.  Each of these
 * specialized boundaries includes particular operations that are applicable
 * to each.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.6 $
 *
 * @see FMG.Conductor.dataflow.UpstreamBoundary
 */

public class DownstreamBoundary extends Boundary {

   /**
    * Create a new DownstreamBoundary with an associated UpstreamBoundary.
    * The two are linked together in a linked list.
    */
   public DownstreamBoundary() {
      super();
      lockDir = Direction.down;
      pair = new UpstreamBoundary(this);
      safeInsert(pair, Direction.down);
   }

   /**
    * Create a DownstreamBoundary that is linked to and paried with the
    * given UpstreamBoundary.  This method is normally called by the 
    * UpstreamBoundary constructor.
    * @param other The UpstreamBoundary to link this object to
    * @see FMG.Conductor.dataflow.UpstreamBoundary#UpstreamBoundary()
    */
   public DownstreamBoundary(UpstreamBoundary other) {
      super(other);
   }

   /**
    * Obtain the pair to this boundary.
    * @return The UpstreamBoundary that is paired with this object.
    */
   UpstreamBoundary pair() {
      return (UpstreamBoundary) pair;
   }

   /**
    * Used during contract operations, this method moves the boundary
    * past the given number of bytes of data.  It is assumed that at least
    * this number of bytes are available before the next boundary.
    * Any user-level stream elements encountered will be left in the window
    * in the order they were encountered.
    * @param distance The number of bytes to pass.
    * @return No return value.
    * @see FMG.Conductor.dataflow.AdaptorWindow#contract(int)
    */
   public void advance(int distance) {
      Object origLock = lock;
      synchronized(lock) {
         waitForQueueSpace();

         /* make sure the lock wasn't swapped on us while we waited */
         if (origLock != lock) {
            advance(distance);
            return;
         }

         int downCount = 0;
         StreamElem prevPos = this;

         while (distance > 0) {
            StreamElem se = prevPos.next(Direction.up);

            if (se.isUserLevel()) {
               prevPos = se;     // skip this one to keep it in the window
            } else if (distance >= se.length()) {

               distance -= se.length();
               se.removeSelf();
               safeInsert(se, Direction.down);
               downCount += se.proceed() + (se.isEvent() ? 0 : 1);
            } else {
               // This must be a data fragment!!!
               DataFragment df = (DataFragment) se;
               if (! df.migrateBytesTo(safeNext(Direction.down), distance)) {
                  df.split(distance);
                  df.removeSelf();
                  safeInsert(df, Direction.down);
                  downCount += df.proceed() + 1;
                  distance = 0;
               }
            }
         }


         adjustQueueSize(downCount);
      }
   } 

   /**
    * Used during contract operations, this method moves the boundary
    * up to (but not past) the given pointer.  It is assumed that the pointer
    * is present in the stream prior to the next boundary.
    * Any user-level stream elements encountered will be left in the window
    * in the order they were encountered.
    * @param p The pointer to move to.
    * @return No return value.
    * @see FMG.Conductor.dataflow.AdaptorWindow#contract(FMG.Conductor.dataflow.Pointer)
    */
   public void moveToPointer(Pointer p) {
      Object origLock = lock;
      synchronized (lock) {
         int downCount = 0;

         waitForQueueSpace();

         if (origLock != lock) {
            moveToPointer(p);
            return;
         }

         StreamElem prevPos = this;
         for (StreamElem target=prevPos.next(Direction.up); target != p;
              target=prevPos.next(Direction.up)) {
            if (target.isUserLevel()) {
               prevPos = target;
            } else {
               target.removeSelf();
               safeInsert(target, Direction.down);
               adjustQueueSize(target.proceed());
            }
         }
      }
   }  

   /**
    * Used to obtain upward flowing events during expand() operations and
    * for transmission by an IO object, this method moves this boundary 
    * past the next upward moving event object.
    * @return The event that the boundary was moved past, or null if none 
    *         was present.
    * @see FMG.Conductor.dataflow.comm.IO#getAMessage()
    * @see FMG.Conductor.dataflow.AdaptorWindow#checkForUpwardEvent()
    */
   public StreamElem getAnEvent() {
      Object origLock = lock;
      synchronized (lock) {
         if (origLock != lock) {
            return getAnEvent();
         }

         StreamElem target = safeNext(Direction.down);
         if ((! target.isBoundary()) && (target.flowDir().isUp())) {
            safeSwap(Direction.down);

            // See if there will be more work to do in the future
            StreamElem nextTarget = safeNext(Direction.down);
            if ((nextTarget.isBoundary()) || (! nextTarget.flowDir().isUp())) {
               accessor.serviceComplete(this);
            }

            return target;
         } else {
            accessor.serviceComplete(this);
            return null;
         }
      }
   }

}
