package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import com.sun.image.codec.jpeg.*;
import java.awt.image.BufferedImage;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

public class HttpResponseReducer extends HtmlAdaptor {

   public HttpResponseReducer(AdaptorWindow window) {
      super(window);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      if (contentType.startsWith("text/html") &&
          contentEncoding == null) {
System.out.println(instanceNum + "Handling HTML");
         String contentLengthStr = getHeaderValue("Content-Length");

         if (contentLengthStr == null) {
            writeHeaders();
            markHtmlTitle(Integer.MAX_VALUE);
         } else {
            contentLength += markHtmlTitle(contentLength);
            replaceHeaderValue("Content-Length", "" + contentLength);
            writeHeaders();
         }

         forwardContent(contentLength);

System.out.println(instanceNum + "Done with HTML");
      } else if (contentType.startsWith("image/gif")) {
System.out.println(instanceNum + "Handling GIF");
         writeHeaders();

         handleGif(contentLength);

System.out.println(instanceNum + "Done with GIF");
      } else if (contentType.startsWith("image/jpeg")) {
System.out.println(instanceNum + "Handling JPEG");

         handleJpeg(contentLength);

System.out.println(instanceNum + "Done with JPEG");
      } else {  // I don't know what it is, just forward it
System.out.println(instanceNum + "Handling unknown data");
         writeHeaders();
         forwardContent(contentLength);
System.out.println(instanceNum + "Done with unknwon data");
      }

System.out.println(instanceNum + ": Done with content");
   }

   int markHtmlTitle(int contentLength) throws AsyncEventException {
      DataAccessPointer startP = new DataAccessPointer();
      DataAccessPointer endP = null;

      currentPos.insertPointer(startP);

      try {
         while (true) {
            contentLength -= advanceToTag(startP, contentLength);
            if (contentLength == 0) {    // no more tags, stop looking
               return 0;
            }
 
            if (testTagName(startP, "title")) { // found!
               break;
            }

            if (testTagName(startP, "body")) {  // stop looking
               return 0;
            }
            contentLength -= startP.movePastByte((byte) '>');
         }

         // at this point, startP is before <title>

         endP = new DataAccessPointer();
         startP.insertPointer(endP);

         endP.movePastByte((byte) '>');

         advanceToTag(endP);
         while (! testTagName(endP, "/title")) {
            if (testTagName(endP, "body")) {
               return 0;
            }
            endP.movePastByte((byte) '>');
            advanceToTag(endP);
         }

         // at this point endP follows the title text.

// TODO: why did calling this method without a direction hang?
         int titleLen = startP.distanceTo(endP, Direction.up);
         byte[] buf = new byte[titleLen + 4];

         startP.getBytes(buf, 0, 0, titleLen);

         // add "(C)" to the end of the title
         buf[titleLen] = (byte) ' ';
         buf[titleLen+1] = (byte) '(';
         buf[titleLen+2] = (byte) 'C';
         buf[titleLen+3] = (byte) ')';

//IOManager.dumpAllDatapaths();
         startP.replaceBytes(buf, 0, titleLen + 4, 0, titleLen);
//IOManager.dumpAllDatapaths();

         // return the change in data size;
         return 4;
      } catch (AsyncEventException e) {
         throw e;
      } finally {
         // clean up
         startP.removeSelf();
         if (endP != null) {
            endP.removeSelf();
         }
      }
   }

   protected void handleGif(int contentLength) throws AsyncEventException {
      WindowInputStream is = new WindowInputStream(window, 
                                           currentPos, contentLength);
      WindowOutputStream os = new WindowOutputStream(is);

// Eventually, we want to put code here to interpret the image and
// reduce it
      int len;
      byte[] buf = new byte[65536];

      try {

         while ((len = is.read(buf, 0, 65536)) >= 0) {
            os.write(buf, 0, len);
         }

         os.close();

      } catch (IOException e) {
         throw new RuntimeException("Case not handled.");
      }
   }

   protected void handleJpeg(int contentLength) throws AsyncEventException {
      WindowInputStream is = new WindowInputStream(window, 
                                           currentPos, contentLength);
      WindowOutputStream os = new WindowOutputStream(is);
      os.setSupressFlush(true);
      os.setAutoFlush(false);

      try {
System.out.println("Decoding image");
         JPEGImageDecoder decoder = JPEGCodec.createJPEGDecoder(is);
         BufferedImage image = decoder.decodeAsBufferedImage();

System.out.println("Encoding image (at low quality)");
         JPEGEncodeParam param = JPEGCodec.getDefaultJPEGEncodeParam(image);
         param.setQuality((float) .2, false);
         JPEGImageEncoder encoder = JPEGCodec.createJPEGEncoder(os, param);
         encoder.encode(image);

         replaceHeaderValue("Content-Length", "" + os.bytesWritten());
         writeHeaders();

         os.setSupressFlush(false);
         os.flush();
         os.close();
      } catch (IOException e) {
         throw new RuntimeException("Case not handled.");
      } catch (ImageFormatException e) {
         e.printStackTrace();
         throw new RuntimeException("Case not handled.");
      }
   }
}
