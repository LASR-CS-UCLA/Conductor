package FMG.Conductor.util;

public final class LockCore {
   private static final int MAX_LOCKS = 3;
   private Lock[] locks = new Lock[MAX_LOCKS];
   private Thread owner;  /* thread that owns the lock (null if unlocked) */
   private LockCore replacement;

   public synchronized void lock() throws InterruptedException, 
                                          LockCoreReplacedException {
      Thread currentThread = Thread.currentThread();

      while ((owner != null) && (owner != currentThread)) {
         wait();
      }

      if (replacement != null) {
         throw new LockCoreReplacedException(this, replacement);
      }

      owner = currentThread;
   }

   public synchronized void unlock() {
      if (owner != Thread.currentThread()) {
         throw new RuntimeException("Must own a lock to unlock it.");
      }
      owner = null;
      notifyAll();
   }

   public synchronized void addLock(Lock l) {
      for (int i = 0; i < MAX_LOCKS; i++) {
         if (locks[i] == null) {
            locks[i] = l;
            return;
         }
      }
      throw new RuntimeException("Can only set " + MAX_LOCKS + 
                                 " Locks for a LockCore");
   }

   public synchronized void removeLock(Lock l) {
      for (int i=0; i < MAX_LOCKS; i++) {
         if (locks[i] == l) {
            locks[i] = null;
            return;
         }
      }
      throw new RuntimeException("attempted to remove nonexistent lock " + 
                                 "from core");
   }

   public synchronized void notifyLocks() {
      if (owner != Thread.currentThread()) {
         throw new RuntimeException("Must own the LockCore to notify its " + 
                                    "Lock objects.");
      }

      for (int i = 0; i< MAX_LOCKS; i++) {
         if (locks[i] != null) {
            locks[i].coreHadEvent();
         }
      }
   }

   public synchronized void replaceCore(LockCore newCore) {
      if (owner != Thread.currentThread()) {
         throw new RuntimeException("Must own a LockCore to replace it.");
      }

      replacement = newCore;
      notifyAll();
      notifyLocks();
   }
}
