package FMG.Conductor.dataflow;

import java.util.Hashtable;
import java.util.Enumeration;

import FMG.Conductor.comm.ConnID;

/**
 * The SessionTable object is a collection of Session objects.  It allows
 * any object that has a handle to a particular SessionTable object to share
 * handles to those sessions.  This object allows sessions to be created,
 * accessed by connection ID, or destroyed.
 * <p>
 * Access to a particular SessionTable object should be limited.  Any object
 * that can access a SessionTable object can obtain all of the Session objects
 * it contains.  See the note in the Session object for further security 
 * concerns.
 * <p>
 * Note that in Conductor, there is normally only one instantiated SessionTable
 * at a time.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $ $Date: 2001/04/25 00:18:05 $
 */

public class SessionTable {

   /** The list of sessions handled by a given SessionTable */
   protected Hashtable sessions = new Hashtable();

   /**
    * Create a session object with a unique connection ID for a newly 
    * intercepted connection.
    * @return The handle to a new session object.
    */
   public Session createUniqueSession() {
      Session ret = new Session(this);
      sessions.put(ret.connID, ret);

      return ret;
   }

   /**
    * Get the session object with a particular connection ID.  If none exists,
    * create one.
    * @param connID The connection id of interest.
    * @return The handle to the session object for this connection ID.
    */
   public synchronized Session getSession(ConnID connID) {
      Session ret = (Session) sessions.get(connID);

      if (ret == null) {
         connID = connID.duplicate();
         ret = new Session(connID, this);
         sessions.put(ret.connID, ret);
      }

      return ret;
   }

   /**
    * Remove a session with a particular connection ID.  This method is 
    * normally only called from the session object itself.
    * @param connID The id of the session to remove.
    * @return No return value.
    */
   public void removeSession(ConnID connID) {
      sessions.remove(connID);
   }

   /**
    * Obtain a list of all session objects known to this SessionTable.
    * This method is intended for debugging purposes only.
    * @return An enumeration of all Session objects known to this object.
    */
   public Enumeration getSessions() {
      return sessions.elements();
   }

}
