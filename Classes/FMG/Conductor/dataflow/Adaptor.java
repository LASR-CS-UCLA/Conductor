package FMG.Conductor.dataflow;

import java.lang.reflect.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public abstract class Adaptor extends Job {
   protected AdaptorWindow window;
   private String adaptorName;

   public Adaptor(AdaptorWindow window) {
      this.window = window;
   }

   public void run() {
      if (Debug.level > Debug.DEBUG_AID) {
         currentThread.setName(adaptorName);
      }
      handleFlow();
      currentThread.yield();
      window.removeSelf();
   }

   protected abstract void handleFlow();

   public static void createNewAdaptor(String name, AdaptorWindow window) {
      try {
         /* get the appropriate constructor */
         Class adaptorClass = Class.forName(name);
         Class[] constructorArgTypes = { AdaptorWindow.class };
         Constructor cons = adaptorClass.getConstructor(constructorArgTypes);

         /* call constructor */
         Object[] constructorArgs = new Object[1];
         constructorArgs[0] = window;
         Adaptor adaptor = (Adaptor) cons.newInstance(constructorArgs);

         adaptor.adaptorName = name;

         /* start a thread for this adaptor */
         ThreadRecycler.startNewJob(adaptor);
      } catch (ClassNotFoundException e) {
         throw new RuntimeException(e.toString());
      } catch (NoSuchMethodException e) {
         throw new RuntimeException(e.toString());
      } catch (InstantiationException e) {
         throw new RuntimeException(e.toString());
      } catch (InvocationTargetException e) {
         throw new RuntimeException(e.toString());
      } catch (IllegalAccessException e) {
         throw new RuntimeException(e.toString());
      }
   }
}
