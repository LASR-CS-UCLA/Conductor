package FMG.Conductor.dataflow.messages;

import java.io.*;
import java.util.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.comm.RawIO;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.planning.messages.PlanDistro;
import FMG.Conductor.planning.Path;

/**
 * The SwitchPlan message causes the installation of a new plan along
 * the data path.  Data following this message will be adapted according
 * to a new plan.  Plan changes are executed when the object enters a new
 * StreamAccessor.  This message flows with the flow of data from the 
 * planner node, to the root node, and back to the planner node.
 * <p>
 * This object indicates the version of the plan to install.  The actual
 * plan is transmitted via the planning path.  This object includes a method
 * that aids in getting a handle on the proper plan.  Once obtained, a copy 
 * of this handle is cached for future use.
 * <p>
 * This object is fully recyclable to prevent rapid re-creation of objects.
 *
 * @author Mark Yarvis
 * @version $Revision: 1.23 $
 * @see FMG.Conductor.dataflow.StreamAccessor
 * @see FMG.Conductor.planning.messages.PlanDistro
 */

public class SwitchPlan extends StreamElem implements Message {

   /** The recycler for messages of this class */
   private static Recycler recycler = new Recycler(SwitchPlan.class);


   /** The id of this connection.  Usef to fetch the plan. */
   public ConnID connID = new ConnID();

   /** The version number of the plan to switch to. */
   public int version;

   /** Is this the second leg of the round trip journey? */
   public boolean secondLeg;


   /** The plan we're switching to */
   protected PlanDistro plan;

   /** 
    * The list of adaptors, specified in the plan, to be installed on this 
    * node. 
    */
   protected String[] adaptors;

   /**
    * The number of adaptors already installed on this node.
    */
   protected int installed;

   /** Used in a kludge to remember the last RawIO object we exited. */
   private RawIO lastRawIO = null;

   /** The id assigned to messages of this type */
   private static int messageID = -1;

   /**
    * Register a prototype of this message class with BasicMessageInputStream
    * so that it can be read and written.
    * @return No return value.
    * @see FMG.Conductor.comm.BasicMessageInputStream
    */
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   /**
    * Get the id that is assigned to messages of this type.
    * @return The id for this message type.
    */
   public int getMessageID() {
      return messageID;
   }

   /**
    * Read a message of this type from the input stream.  Presumably the
    * message was written using <code>sendSelf()</code>.  This method is
    * normally called on the prototype that was registered with
    * BasicMessageInputStream.
    * @param is The input stream to read from.
    * @return A new message of type SwitchPlan that contains the data
    *         read from the stream.
    * @exception java.io.IOException if an error occurs while reading from the
    *                                stream.
    * @see FMG.Conductor.comm.BasicMessageInputStream
    */
   public Message readNewMessage(DataInputStream is) throws IOException {
      return SwitchPlan.getNewMessage(is);
   }

   /**
    * Create a new (or recycled) SwitchPlan object.
    * @param connID The id of this connection.
    * @param version The version number of the plan to install.
    * @return A new (or recycled) SwitchPlan object, initialized as specified.
    */
   public static SwitchPlan getNewMessage(ConnID connID, int version) {  
      SwitchPlan m = (SwitchPlan) recycler.getOne();
      m.connID.copy(connID);
      m.version = version;
      m.secondLeg = false;
      m.plan = null;
      m.adaptors = null;
      return m;
   }
   
   /**
    * Read a message of this type from the input stream.  Presumably the
    * message was written using <code>sendSelf()</code>.
    * @param is The input stream to read from.
    * @return A new message of type SwitchPlan that contains the data
    *         read from the stream.
    * @exception java.io.IOException if an error occurs while reading from the
    *                                stream.
    */
   public static SwitchPlan getNewMessage(DataInputStream is) 
                                                       throws IOException {
      SwitchPlan m = (SwitchPlan) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }
 
   /**
    * Initialize the data members of this object from the input steram.
    * Presumably the data was written using <code>sendSelf()</code>.
    * @param is The input stream to read from.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while reading from the
    *                                stream.
    */
   public void receiveSelf(DataInputStream is) throws IOException {
      connID.readSelf(is);
      version = is.readInt();
      secondLeg = is.readBoolean();
      plan = null;
      adaptors = null;
   }

   /**
    * Write the data members of this object to the output stream.
    * Presumably the data will be read using <code>receiveSelf()</code>.
    * @param os The output stream to write to.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while writing to the
    *                                stream.
    */
   public void sendSelf(DataOutputStream os) throws IOException {
      connID.writeSelf(os);
      os.writeInt(version);
      os.writeBoolean(secondLeg);
   }

   /**
    * This is not a valid call for objects of this type.  A RuntimeException
    * will result.
    * @param os The output stream to write to.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while writing to the
    *                                stream.
    */
   public void writeToRaw(OutputStream os) throws IOException {
      throw new RuntimeException("This souldn't happen!!!");
   }

   /**
    * Get the plan that is supposed to be installed form the appropriate 
    * Path object.  Note that this call can block until such time as the 
    * plan is actually received on the planning path.
    * @param session The session object for this stream.
    * @return A hanlde to the PlanDistro object
    */
   private PlanDistro getPlan(Session session) {
      if (plan == null) {
         plan = session.getPath().getPlan(version);
         adaptors = null;
      }
      return plan;
   }

   /**
    * Get the name of the next adaptor to install on this node.
    * <p>
    * TODO: this is really meant as a temporary hack.
    * @param session The session object for this stream.
    * @return A string containing the class name of the next adaptor to 
    *         install.
    */
   private String getNextAdaptor(Session session) {
      if (adaptors == null) {
         adaptors = getPlan(session).getLocalAdaptors(direction());
         installed = 0;
      }

      /*
       * HACK: currently this works because the array is guaranteed to be big
       * enough and has a null element at the end
       */
      return adaptors[installed];
   }

   /**
    * Is the named adaptor going to be called for in the plan (ie, is it 
    * coming up in the plan)?
    * @param session The session object for this stream.
    * @param targetAdaptor The class name of the adaptor in question.
    * @return True iff the given adaptor is named in the plan as being 
    *         installed on this node sometime after the previously installed 
    *         adaptors.
    */
   private boolean isAdaptorComingUp(String targetAdaptor, Session session) {
      if (adaptors == null) {
         adaptors = getPlan(session).getLocalAdaptors(direction());
         installed = 0;
      }

      for (int i=installed; adaptors[i]!=null; i++) {
         if (adaptors[i].equals(targetAdaptor)) {
            return true;
         }
      }
      return false;
   }

   /**
    * Which half of the user flow are we currently installing on.  During the
    * first leg, this will be <code>Direction.down</code>.  During the second
    * leg, this will be <code>Direction.up</code>.
    * <p>
    * <b>Warning:</b> Do not confuse this with the direction, relative to 
    *                 the data flow.
    * @return Either Direction.up, or Direction.down depending on which leg
    *         of the journey we're on.
    */
   public Direction direction() {
      return (secondLeg ? Direction.up : Direction.down);
   }

   /**
    * Check off the current adaptor as installed.
    * <p>
    * TODO: this is really meant as a temporary hack.
    * @return A string containing the class name of the next adaptor to 
    *         install.
    */
   private void checkOffNextAdaptor() {
      installed++;
   }

   /**
    * Called when the recycler is about the recycle this object.  In 
    * particular, if a plan was taken from the Path object, it has been
    * slated to be retained.  So, we have to recycle it, to give up our
    * claim on this object.
    */
   public void recycling() {
      super.recycling();
      if (plan != null) {
         plan.recycle();
      }
   }

   /**
    * Install all remaining adaptors at the point where this object is 
    * currently located.  This method is normally called from an IO object
    * immediately before leaving a node.  Note that this method changes the 
    * boundaries of the calling AdaptorWindow or IO object.
    * @param session The session object for this connection.
    * @return No return value.
    */
   public void installAdaptors(Session session) {
      installAdaptors(null, session);
   }

   /**
    * Determine if two adaptors are the same.  This is currently implemented
    * as a string comparison.
    * @param a1 The first adaptor name to compare.
    * @param a2 The first adaptor name to compare.
    * @return True, iff both strings are non-null and contain the same value.
    *         False, otherwise.
    */
   private boolean sameAdaptors(String a1, String a2) {
      if (a1 == null) {
         return (a2 == null);
      } else {
         return a1.equals(a2);
      }
   }

   /**
    * Install any adaptors, up to the named adaptor, where this object is 
    * currently located.  This method is normally called from an 
    * AdaptorWindow.  Note that this method changes the boundaries of the
    * calling AdaptorWindow or IO object.
    * @param currentAdaptor The name of the adaptor after the last one 
    *             that should be installed.  If null, install all adaptors.
    * @param session The session object for this connection.
    * @return Returns true iff the current adaptor was called for in this 
    *         plan.  If false is returned, the current adaptor had better 
    *         forward this message and then die.
    */
   public boolean installAdaptors(String currentAdaptor, Session session) {

      // There is a current adaptor, but it's not coming up in the plan!
      // It must be a deletion.
      if ((currentAdaptor != null) && 
          (!isAdaptorComingUp(currentAdaptor, session))) {
         return false;
      }

      for (String adaptor = getNextAdaptor(session); 
           ! sameAdaptors(adaptor, currentAdaptor);
           adaptor = getNextAdaptor(session)) {

         if (Debug.on) {
            Debug.println(Debug.DATAFLOW, Debug.MOREINFO,
                          "In installAdaptors, next adaptor is " + adaptor);
         }

         UpstreamBoundary oldUB = (UpstreamBoundary) next(Direction.up);

         /* create a new pair, and insert it */
         UpstreamBoundary newUB = new UpstreamBoundary();
         insert(newUB, Direction.up);

         /* create the new adaptor with appropriate bounds */
         new AdaptorWindow(adaptor, session, oldUB, newUB.pair());

         checkOffNextAdaptor();
      }

      if (currentAdaptor != null) {
         checkOffNextAdaptor();
      }

      return true;
   }

   /**
    * Get the address of the interface for the next node after this one, 
    * as specified by the plan.
    * @param session The session object for this stream.
    * @return The node id of the next node.
    */
   public NodeID getNextInterface(Session session) {
      return getPlan(session).getNextInterface(direction());
   }

   /**
    * Determine the direction of flow for this object.
    * @return Always <clode>Direction.neutral</code>
    */
   public Direction flowDir() {
      return Direction.neutral;
   }

   /**
    * Is this object an event?
    * @return Always returns true.
    */
   public boolean isEvent() {
      return true;
   }

   /**
    * Switch to the next leg of the journey.
    * @return True if we're now on the second leg, False if we completed the
    *         second leg (ie, should we continue?).
    */
   public boolean nextLeg() {
      if (secondLeg) {
         return false;
      } else {
         secondLeg = true;
         adaptors = null;
         return true;
      }
   }

   /**
    * Proceed along the data strea in a neutral direction.  This includes
    * causing any RawIO we've just left to start allowing a data flow in
    * this direction and a call to <code>neutralProceed()</code>.
    * @return The net change in the number of DataFragment objects in the
    *         stream.
    */
   public int proceed() {
      // TODO: fix this kludge!!!
      if (lastRawIO != null) {
         lastRawIO.startInput();
         lastRawIO = null;
      }

      return neutralProceed();
   }

   /**
    * Handle the case in which this object enters an area controlled by a
    * StreamAccessor.  Just call the StreamAccessor's method for handling
    * this object.
    * @param sa The StreamAccessor that this object just entered.
    * @return True iff this object still needs to be dealt with upon return.
    * @exception FMG.Conductor.dataflow.AsyncEventException
    *                     Can be thrown to alert the StreamAccessor (who is the
    *                     usual caller) that somethign unusual happened.
    */
   public boolean handleEntry(StreamAccessor sa) throws AsyncEventException {
      if (Debug.on) {
         Debug.println(Debug.DATAFLOW, Debug.EXTRAINFO, 
                       sa + ": got SwitchPlan");
      }

      return sa.handleEventEntry(this);
   }

   /**
    * Handle the case in which this object is about to exit a StreamAccessor.
    * Just call the StreamAccessor's method for handling exits of this object.
    * @param sa The StreamAccessor that this object is about to exit.
    * @return True iff the caller should care that the exit path is closed.
    */
   public boolean handleExit(StreamAccessor sa) {
      if (Debug.on) {
         Debug.println(Debug.DATAFLOW, Debug.EXTRAINFO, 
                       sa + ": SwitchPlan exiting");
      }

      if (sa instanceof RawIO) {
         lastRawIO = (RawIO) sa;
      }
      return sa.handleEventExit(this);
   }

   public String toString() {
      return "SwitchPlan[" + connID + "," + version + "," + secondLeg + "]";
   }
}
