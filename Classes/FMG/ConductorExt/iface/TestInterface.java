package FMG.ConductorExt.iface;

import FMG.Conductor.iface.Interface;

import java.util.*;

public class TestInterface extends Interface {

   protected void runInterface() {
      for (int i=0; i<10000; i++) {
         doTest();
         try {
            Thread.currentThread().sleep(1000);
         } catch (InterruptedException e) {
            System.out.println("Thread was interrupted");
         }

      }
   }

   public static void doTest() {
      long val = (new Random()).nextLong();

long start = System.currentTimeMillis();
   
      for (long i=0; i<200000; i++) {
Object o = new byte[10000];
         val = val + 5;
         if ((i & 1) == 1) {
            val = val * 9; 
         } else {
            val = val >> 1;
         }
      }

long end = System.currentTimeMillis();

      System.out.println("Test runtime was = " + (end - start));
   }
}
