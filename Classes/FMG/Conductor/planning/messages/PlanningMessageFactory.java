package FMG.Conductor.planning.messages;

import java.io.*;
import java.util.Hashtable;
import java.lang.reflect.*;

public class PlanningMessageFactory {

   private static Object[] consArgs = new Object[1];

   protected static Class[] recognizedMessages = {
      PlanPathInitMessage.class,
      PlanningInfo.class,
      PlanningDone.class,
      PlanDistro.class };

   protected static Constructor[] construc =
                           new Constructor[recognizedMessages.length];
   protected static Hashtable idTable = new Hashtable();


   static {
      setupHashtable();
      setupConstructorArray();
   }

   private static void setupHashtable() {
      for (int i=0; i<recognizedMessages.length; i++) {
         idTable.put(recognizedMessages[i], new Integer(i));
      }
   }

   private static void setupConstructorArray() {
      Class[] consArgTypes = { DataInputStream.class };
      int i = 0;

      try {
         for (i=0; i<recognizedMessages.length; i++) {
            Constructor c = recognizedMessages[i].
                                getConstructor(consArgTypes);
            construc[i]=c;
         }
      } catch (NoSuchMethodException e) {
         System.err.println("Couldn't get constructor for class " +
                            recognizedMessages[i].getName());
         System.exit(1);
      }
   }

   public static PlanningMessage readMessage(DataInputStream is) 
                                                       throws IOException {
      int type = is.read();

      if (type<0) {
         throw new IOException("Bad read");
      }

System.out.println("Got message type:" + type);
      if ((type >= construc.length) || (construc[type] == null)) {
         System.err.println("Got message of unknown type:" + type);
         System.exit(1);
         return null; // Not reached
      } else {
         try {
            consArgs[0]=is;
            return (PlanningMessage) construc[type].newInstance(consArgs);
         } catch (InvocationTargetException e) {
            Throwable origE = e.getTargetException();
            if (origE instanceof IOException) {
               throw (IOException) origE;
            } else {
               System.err.println("Constructor threw unexpected exception: " + 
                                  origE);
               System.exit(1);
               return null; // Not reached
            }
         } catch (Exception e) {
            System.err.println("Error constructing message object: " + e);
            System.exit(1);
            return null; // Not reached
         }
      }
   }

   public static void writeMessage(DataOutputStream os, PlanningMessage m) 
                                                         throws IOException {
      Integer i = (Integer) idTable.get(m.getClass());

      if (i == null) {
         System.err.println("Received unknown message type: " + m.getClass());
         System.exit(1);
      }

      os.write(i.intValue());
      m.writeToStream(os);
   }
}
