package FMG.ConductorExt.adaptors;

import java.io.*;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor saves the data stream into a file named 
 * /tmp/StreamSaver.out.<N>, where <N> is chosen to make the filename
 * unique.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.4 $      
 */

public class StreamSaver extends Adaptor {

   private static String FILE_PREFIX = "/tmp/StreamSaver.out.";

   protected FileOutputStream out;

   public StreamSaver(AdaptorWindow window, String parameter) {
      super(window, parameter);
      File outFile = pickNewFile();
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + " saving to file: " + outFile);
      }

      try {
         out = new FileOutputStream(outFile);
      } catch (IOException e) {
         throw new RuntimeException("Case not handled");
      }
   }

   public File pickNewFile() {
      File file;

      for (int i = 0; true; i++) {
         file = new File(FILE_PREFIX + i);
         if (! file.exists()) {
            return file;
         }
      }
   }

   public void handleFlow() {
      try {
         if (Debug.on) {
            Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
         }

         byte[] buf = new byte[500];

         DataAccessPointer p = new DataAccessPointer();
         window.insertPointer(p);

         while (true) {
            try {
               int len = window.expand();
               if (Debug.on) {
                  Debug.println(Debug.ADAPTOR, Debug.DETAIL,
                                this + " saving " + len + " bytes");
               }

               while (len > 0) {
                  int writeLen = (len < buf.length ? len : buf.length);
                  p.getBytes(buf, 0, 0, writeLen);
                  out.write(buf, 0, writeLen);
                  p.advance(writeLen);
                  window.contract(p);
                  len -= writeLen;
               }
            } catch (AsyncEventException e) {
               if (window.inputClosed() || window.outputClosed()) {
                  if (Debug.on) {
                     Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
                  }
                  p.removeSelf();
                  out.close();
                  window.closeOutput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  throw new RuntimeException("Case not handled");
               }
            }
         }
      } catch (IOException e) {
         throw new RuntimeException("Case not handled");
      }
   }
}
