package FMG.ConductorExt.adaptors.pop3;
   
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

import java.io.*;
import java.util.zip.*;

/*
 * This adaptor is used to compress mail messages downloaded using the POP3 
 * protocol.  Due to the typically bloated state of mail attachments (due to
 * encoding, the compression ratios can be huge.  The standard Java 
 * compression classes are used.
 * <p>
 * This adaptor should be used in conjunction with the MessageDecompressor, 
 * which should be downstream.
 * <p>
 * This adaptor assumes that some sort of Pop3RequestAdaptor is present
 * on the same node to decipher the request, so we know what type of response 
 * to expect.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $      
 */
public class MessageCompressor extends Pop3ResponseAdaptor {

   static final String COMPRESSED_RESULT = "*COMP";

   public MessageCompressor(AdaptorWindow window) {
      super(window);
   }

   protected void compressMessage() throws AsyncEventException {
// TODO: elminate this, since it requires the entire message to be read first
      int origLen = getRemainingMultiLineLen();

      WindowInputStream wis = new WindowInputStream(window, currentPos,
                                                               origLen);
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setAutoFlush(true);
      try {
//         GZIPOutputStream os = new GZIPOutputStream(wos);
         DeflaterOutputStream os = new DeflaterOutputStream(wos);

         byte[] buf = new byte[10240];

         while(true) {
            int len = wis.read(buf);
            if (len == -1) {
               os.finish();
               break;
            }
            os.write(buf, 0, len);
         }
         wos.close();

         if (Debug.on) {
            int newLen = wos.bytesWritten();
            Debug.println(Debug.ADAPTOR, Debug.INFO, 
                          this + ": Message compressed from " + origLen + 
                          " to " + newLen + " bytes (" + 
                          percentChange(origLen, newLen) + "%)");
         }
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }

   private final int percentChange(int origSize, int newSize) {
      if (origSize == 0) {
         return 0;
      } else {
         return (((origSize - newSize) * 100) / origSize);
      }
   }

   protected boolean handleResponse(ReadOnlyRequest request, 
                                    boolean isInitialHandshake)
                                                 throws AsyncEventException {

      if (! isInitialHandshake && response.successfulResult()) {
         String command = request.getCommand();
         if (command.equalsIgnoreCase("TOP") || 
             command.equalsIgnoreCase("RETR")) {

            response.replaceResult(COMPRESSED_RESULT);
            writeResponse();

            compressMessage();
            return true;
         }
      }

      // if we didn't handle it above
      return super.handleResponse(request, isInitialHandshake);
   }

}
