package FMG.Conductor.util;

public class LockCoreReplacedException extends Exception {
   public LockCore orig;
   public LockCore replacement;

   public LockCoreReplacedException(LockCore orig, LockCore replacement) {
      this.orig = orig;
      this.replacement = replacement;
   }
}
