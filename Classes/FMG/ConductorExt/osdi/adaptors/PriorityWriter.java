package FMG.ConductorExt.osdi.adaptors;

public interface PriorityWriter {
   // return true if there's more to read
   public abstract boolean doAWriteCycle() throws Exception;
}
