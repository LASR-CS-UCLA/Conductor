package FMG.Conductor.iface;

import java.io.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.util.Debug;

public class RCInterface extends TimestampInterface {

   protected static String PID_FILE =
       Conductor.getFilenameProperty("RCInterface.PidFile", 
                                     "/var/run/conductor.pid");

   protected void touchPidFile() {
      try {
         FileWriter fw = new FileWriter(PID_FILE);
         fw.close();
      } catch (IOException e) {
         Debug.println("Error writing PID file '" + PID_FILE + "': " + e);
         System.exit(1);
      }
   }

   protected void runInterface() {
      Debug.println("Conductor is ready for connections");
      touchPidFile();
      if (Debug.on) {
         runTimer();
      }
   }
}
