package FMG.ConductorExt.adaptors.http;

import java.util.zip.*;
import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

/**
 * This adaptor takes data that gzip encoded and uncompresses it.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version  $Revision: 1.3 $
 */

public class DecompressData extends HttpResponseAdaptor {

   private static final String ORIG_ENCODING_HEADER = 
                                     CompressText.ORIG_ENCODING_HEADER;

   public DecompressData(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      if ((contentEncoding != null) && 
          contentEncoding.equalsIgnoreCase("gzip")) {
         contentLength = decompressData(contentLength);
      }

      String origEncoding = header.getHeaderValue(ORIG_ENCODING_HEADER);

      if (origEncoding != null) {
         header.replaceHeaderValue("Content-Encoding", origEncoding);
         header.deleteHeader(ORIG_ENCODING_HEADER);
      }

      writeHeaders();
      forwardContent(contentLength);
   }

   int decompressData(int contentLength) throws AsyncEventException {
      WindowInputStream wis = new WindowInputStream(window, currentPos);
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setAutoFlush(false);
      wos.setSupressFlush(true);
      try {
         GZIPInputStream is = new GZIPInputStream(wis);

         byte[] buf = new byte[10240];

         try {
            while(true) {
               int len = is.read(buf);
               if (len == -1) {
                  break;
               }
               wos.write(buf, 0, len);
            }
         } catch (EOFException e) {}
         wis.close();
         wos.close();
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }

      header.replaceHeaderValue("Content-Length", "" + wos.bytesWritten());
      header.deleteHeader("Content-Encoding");

      return wos.bytesWritten();
   }
}
