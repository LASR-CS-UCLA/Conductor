package FMG.Conductor.planning.comm;

import java.io.*;
import java.lang.reflect.*;
import java.util.Hashtable;

import FMG.Conductor.planning.messages.*;

class PlanningInputStream {

   private DataInputStream is;
   Object[] consArgs = new Object[1];

   private static Class[] recognizedMessages = {
      PathRequest.class,
      PlanPathInitMessage.class,
      PlanningInfo.class,
      PlanningDone.class };

   private static Constructor[] construc = 
                           new Constructor[PlanningMessage.MAX_MESSAGE_TYPES];

   static {
      Class[] consArgTypes = { DataInputStream.class };
      int i = 0;
      Method getType = null;

      try {
         getType = PlanningMessage.class.getMethod("type", new Class[] {});
      } catch (Exception e) {
         System.err.println("Failed to get type() method: " + e);
         System.exit(1);
      }

      try {
         for (i=0; i<recognizedMessages.length; i++) {
            Byte type = (Byte) getType.invoke(recognizedMessages[i], 
                                              new Object[] {});

            Constructor c = recognizedMessages[i].
                                getConstructor(consArgTypes);
            construc[type.intValue()]=c;
         }
      } catch (InvocationTargetException e) {
         System.err.println("Exception thrown from type() method in class " +
                            recognizedMessages[i].getName());
         System.exit(1);
      } catch (IllegalAccessException e) {
         System.err.println("Couldn't access type() method in class " +
                            recognizedMessages[i].getName());
         System.exit(1);
      } catch (NoSuchMethodException e) {
         System.err.println("Couldn't call type() method in class " +
                            recognizedMessages[i].getName());
         System.exit(1);
      }
   }

   PlanningInputStream(InputStream is) {
      this.is = new DataInputStream(is);
      consArgs[0] = this.is;
   }

   PlanningMessage readMessage() throws IOException {
      int type = is.read();

      if (type<0) {
         throw new IOException("Bad read");
      }

System.out.println("Got message type:" + type);
      if ((type >= PlanningMessage.MAX_MESSAGE_TYPES) || 
          (construc[type] == null)) {
         System.err.println("Got message of unknown type:" + type);
         System.exit(1);
         return null; // Not reached
      } else {
         try {
            return (PlanningMessage) construc[type].newInstance(consArgs);
         } catch (Exception e) {
            System.err.println("Error constructing message object: " + e);
            System.exit(1);
            return null; // Not reached
         }
      }
   }
}
