package FMG.Conductor.util;

public final class Lock {
   private static final int MAX_MONITORS = 2;
   private LockMonitor[] monitors = new LockMonitor[MAX_MONITORS];
   private LockCore core;

   public Lock() {
      setCore(new LockCore());
   }

   public Lock(Lock l) {
      setCore(l.core);
   }

   private void setCore(LockCore newCore) {
      if (core != null) {
         core.removeLock(this);
      }
      core = newCore;
      core.addLock(this);
   }

   public void lock() throws InterruptedException {
      while (true) {
         try {
            LockCore origCore = core;
            origCore.lock();
            /* was this the lock I set out to get? */
            if (core == origCore) {
               return;
            }
            /* someone must have used split(), and I got the wrong LockCore */
            origCore.unlock();
         } catch (LockCoreReplacedException e) {
            if (core == e.orig) {
               setCore(e.replacement);
            }
         }
      }
   }

   public void unlock() {
      core.unlock();
   }

   public void addMonitor(LockMonitor lm) {
      for (int i = 0; i < MAX_MONITORS; i++) {
         if (monitors[i] == null) {
            monitors[i] = lm;
            return;
         }
      }
      throw new RuntimeException("can only set " + MAX_MONITORS + 
                                 " monitors for a lock");
   }

   public void removeMonitor(LockMonitor lm) {
      for (int i=0; i < MAX_MONITORS; i++) {
         if (monitors[i] == lm) {
            monitors[i] = null;
            return;
         }
      }
      throw new RuntimeException("attempted to remove nonexistent monitor");
   }

   /* called when you want all monitors assocaited with our core of a change */
   public void notifyMonitors() {
      core.notifyLocks();
   }

   /* called by the core when someone calls notifyMonitors() on a lock */
   void coreHadEvent() {
      for (int i = 0; i< MAX_MONITORS; i++) {
         if (monitors[i] != null) {
            monitors[i].lockHadEvent();
         }
      }
   }

   /* Start using the core from another lock.  Must hold both locks 
      beforehand! Will only hold new lock afterwards. */
   public void merge(Lock other) {
      LockCore oldCore = other.core;
      other.core.replaceCore(core);
      oldCore.unlock();
   }

   /* Stop sharing core with other locks.  Must hold the lock beforehand! */
   public void split() {
      LockCore newCore = new LockCore();
      try {
         newCore.lock();
      } catch (LockCoreReplacedException e) {
         throw new RuntimeException("This can't happen");
      } catch (InterruptedException e) {
         throw new RuntimeException("This can't happen");
      }

      core.removeLock(this);
      core.unlock();
      core = null;

      setCore(newCore);
   }
}
