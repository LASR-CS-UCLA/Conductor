package FMG.ConductorExt.adaptors.pop3;
   
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

import java.io.*;
import java.util.zip.*;

/*
 * This adaptor is used to decompress mail messages downloaded using the POP3 
 * protocol.  It is assumed that they were previously compressed by a 
 * MessageCompressor adaptor.  The standard Java decompression classes are 
 * used.
 * <p>
 * This adaptor should be used in conjunction with the MessageCompressor, 
 * which should be upstream.
 * <p>
 * This adaptor assumes that some sort of Pop3RequestAdaptor is present
 * on the same node to decipher the request, so we know what type of response 
 * to expect.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $      
 */
public class MessageDecompressor extends Pop3ResponseAdaptor {

   static final String COMPRESSED_RESULT = 
                                    MessageCompressor.COMPRESSED_RESULT;

   public MessageDecompressor(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected void decompressMessage() throws AsyncEventException {

      WindowInputStream wis = new WindowInputStream(window, currentPos);
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setAutoFlush(true);
      try {
//         GZIPInputStream is = new GZIPInputStream(wis);
         InflaterInputStream is = new InflaterInputStream(wis);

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

   }

   protected boolean handleResponse(ReadOnlyRequest request, 
                                    boolean isInitialHandshake)
                                                 throws AsyncEventException {
      if (! isInitialHandshake && 
          response.getResult().equals(COMPRESSED_RESULT)) {
         response.setSuccessfulResult();
         writeResponse();

         decompressMessage();
         return true;
      }

      // if we didn't handle it above
      return super.handleResponse(request, isInitialHandshake);
   }

}
