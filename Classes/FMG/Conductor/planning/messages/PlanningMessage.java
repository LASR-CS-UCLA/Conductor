package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;

public abstract class PlanningMessage extends Message {

   public ConnID connID;

   protected PlanningMessage(ConnID connID) {
      super();
      this.connID = connID;
   }

   public PlanningMessage(DataInputStream is) throws IOException {
      super(is);
      connID = new ConnID(is);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      connID.writeToStream(os);
   }

}
