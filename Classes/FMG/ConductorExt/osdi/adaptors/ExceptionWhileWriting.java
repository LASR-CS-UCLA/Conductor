package FMG.ConductorExt.osdi.adaptors;

public class ExceptionWhileWriting extends Exception {

   public Exception thrown;

   public ExceptionWhileWriting(Exception e) {
      super();
      thrown = e;
   }
}
