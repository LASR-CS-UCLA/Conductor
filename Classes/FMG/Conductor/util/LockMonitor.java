package FMG.Conductor.util;

/* This object should only be owned by one thread.  Synchronization in this 
   object is only used between the associated locks and a single holder 
   of the object.
	- is this true anymore?  it should be the case that we can do a
	  setLock() from another thread (awaking a thread that is waiting)
*/

public final class LockMonitor {
   private static final int MAX_LOCKS = 2;
   private Lock[] locks = new Lock[MAX_LOCKS];

   /* order is important, so let the user select the order. */
   public synchronized void setLock(Lock l, int i) {
      l.addMonitor(this);

      if (i < MAX_LOCKS) {
         locks[i] = l;
      } else {
         throw new RuntimeException("LockMonitor can only handle " + 
                                    MAX_LOCKS + " locks");
      }

      notifyAll();
   }

   public void removeLock(int i) {
      if (i < MAX_LOCKS) {
         locks[i].removeMonitor(this);
         locks[i] = null;
      } else {
         throw new RuntimeException("LockMonitor can only handle " + 
                                    MAX_LOCKS + " locks");
      }
   }

   public void removeLock(Lock l) {
      l.removeMonitor(this);

      for (int i = 0; i < MAX_LOCKS; i++) {
         if (locks[i] == l) {
            locks[i] = null;
            return;
         }
      }

      throw new RuntimeException("LockMonitor doesn't handle this lock");
   }

   public void replaceLock(Lock oldLock, Lock newLock) {
      oldLock.removeMonitor(this);
      newLock.addMonitor(this);

      for (int i=0; i < MAX_LOCKS; i++) {
         if (locks[i] == oldLock) {
            locks[i] = newLock;
            return;
         }
      }

      throw new RuntimeException("LockMonitor doesn't handle this lock");
   }

   public void lockAll() throws InterruptedException {
      for (int i = 0; i < MAX_LOCKS; i++) {
         if (locks[i] != null) {
            locks[i].lock();
         }
      }
   }

   /* all locks must be locked before calling waitAll() */
   public void waitAll() throws InterruptedException {
      synchronized (this) {
         unlockAll();
         wait();
      }
      /* Note, we must release the lock on the local object before trying
       * to re-obtain the locks maintained by the monitor.  Otherwise, we
       * violate lock ordering (since the local lock was last to be obtained)
       */

      lockAll();
   }

   public void unlockAll() {
      for (int i = 0; i < MAX_LOCKS; i++) {
         if (locks[i] != null) {
            locks[i].unlock();
         }
      }
   }

   synchronized void lockHadEvent() {
      notify();
   }
}
