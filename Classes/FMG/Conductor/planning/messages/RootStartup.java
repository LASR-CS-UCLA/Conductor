package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class RootStartup extends PlanningMessage {

   private static Recycler recycler = new Recycler(RootStartup.class);

   public static RootStartup getNewMessage(ConnID connID) {
      RootStartup m = (RootStartup) recycler.getOne();
      m.initMessage(connID);
      return m;
   }

   public static RootStartup getNewMessage(DataInputStream is) 
                                                       throws IOException {
      RootStartup m = (RootStartup) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public void reclaimMessage() {
      recycler.reclaim(this);
   }
   
}
