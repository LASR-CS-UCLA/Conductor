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
 * @version  $Revision: 1.3 $
 */

public class CompressText extends HttpResponseAdaptor {

   public static final String ORIG_ENCODING_HEADER = "Orig-Encoding";
   public static final String ASCII_ART_ENCODING = "asciiart";

   public CompressText(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {

      // compress non-encoded text data
      if ((contentType != null) && contentType.startsWith("text") && 
          (contentEncoding == null)) {
         contentLength = compressData(contentLength);

      // support for a compressible image encoding format
      } else if ((contentEncoding != null) && 
          contentEncoding.equalsIgnoreCase(ASCII_ART_ENCODING)) { 
         contentLength = compressData(contentLength); 

         header.addHeader(ORIG_ENCODING_HEADER, ASCII_ART_ENCODING);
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
