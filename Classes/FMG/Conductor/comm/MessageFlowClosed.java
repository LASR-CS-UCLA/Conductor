package FMG.Conductor.comm;

public class MessageFlowClosed extends Exception {

   public MessageFlowClosed() {
      super();
   }

   public MessageFlowClosed(String msg) {
      super(msg);
   }
}
