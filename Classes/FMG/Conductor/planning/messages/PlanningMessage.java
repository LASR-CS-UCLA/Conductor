package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recyclable;

public abstract class PlanningMessage extends Recyclable implements Message {

   public ConnID connID = new ConnID();

   protected void initMessage(ConnID connID) {
      this.connID.copy(connID);
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      connID.readSelf(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      connID.writeSelf(os);
   }

   public void writeToRaw(OutputStream os) throws IOException {
      throw new RuntimeException("This shouldn't happen!");
   }

}
