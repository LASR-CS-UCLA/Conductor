package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import com.sun.image.codec.jpeg.*;
import java.awt.image.BufferedImage;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

public class ReduceJpeg extends HttpResponseAdaptor {

   public ReduceJpeg(AdaptorWindow window) {
      super(window);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      if (contentType.startsWith("image/jpeg")) {
System.out.println(this + "Handling JPEG");

         handleJpeg(contentLength);

      } else {  // I don't know what it is, just forward it
System.out.println(this + "Handling unknown data");
         writeHeaders();
         forwardContent(contentLength);
      }

System.out.println(this + ": Done with content");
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
