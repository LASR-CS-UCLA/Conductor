package FMG.ConductorExt.adaptors.http;

import java.util.zip.*;
import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

/**
 * This adaptor converts text data to gzip encoded text data.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version  $Revision: 1.1 $
 */

public class CompressText extends HttpResponseAdaptor {

   public CompressText(AdaptorWindow window) {
      super(window);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      if ((contentType != null) && contentType.startsWith("text") && 
          (contentEncoding == null)) {
         contentLength = compressData(contentLength);
      }

      writeHeaders();
      forwardContent(contentLength);
   }

   int compressData(int contentLength) throws AsyncEventException {
      WindowInputStream wis = new WindowInputStream(window, 
                                           currentPos, contentLength);
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setSupressFlush(true);
      wos.setAutoFlush(false);
      try {
         GZIPOutputStream os = new GZIPOutputStream(wos);

         byte[] buf = new byte[10240];

         while (true) {
            int len = wis.read(buf);
            if (len == -1) {
               os.finish();
               break;
            }
            os.write(buf, 0, len);
         }
         wis.close();
         wos.close();
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }

      header.replaceHeaderValue("Content-Length", "" + wos.bytesWritten());
      header.replaceHeaderValue("Content-Encoding", "gzip");

      return wos.bytesWritten();
   }
}
