package FMG.Conductor;

public class Interface {

   public static void createAndStart() {
      String interfaceName = Conductor.getProperty("InterfaceClass");
      Interface iface = null;

      if (interfaceName == null) {
         iface = new Interface();
      } else {
         try {
            Class interfaceClass = Class.forName(interfaceName);
            iface = (Interface) interfaceClass.newInstance();
         } catch (Exception e) {
            System.out.println("Failure loading interface: " + interfaceName);
            e.printStackTrace();
            System.exit(1);
         }
      }
      iface.runInterface();
   }

   protected void runInterface() {
      System.err.println("Ready for incoming connections");
   }

}
