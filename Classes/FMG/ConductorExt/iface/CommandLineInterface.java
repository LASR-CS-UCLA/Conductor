package FMG.Conductor.extensions.iface;

import java.io.*;

import FMG.Conductor.Interface;

public class CommandLineInterface extends Interface {
   protected BufferedReader in = new BufferedReader(
                                          new InputStreamReader(System.in));

   protected void runInterface() {
      System.out.println("Ready for incoming connections");
      try {
         while (true) {
            String s = in.readLine();
            if (s.equals("q") || s.equals("quit")) {
               System.exit(0);
            } else {
               System.out.println("Huh?");
            }
         }
      } catch (IOException e) {
         System.out.println("Exiting on EOF");
         System.exit(0);
      }
   }
}
