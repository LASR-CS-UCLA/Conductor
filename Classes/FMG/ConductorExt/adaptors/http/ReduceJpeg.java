package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import com.sun.image.codec.jpeg.*;
import java.awt.image.BufferedImage;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

/**
 * This adaptor reduces the quality of JPEG images in an HTTP stream.
 * Standard tools from Sun are used to decode and then reencode the
 * images (with a lower quality level).
 * <p>
 * The quality level can be dynamically specified by the planner and passed
 * to the adaptor as a parameter.  The parameter should be a single float
 * value greater than 0 and less than or equal to 1.  If no parameter is 
 * specified, a default quality level will be used.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.9 $      
 */
public class ReduceJpeg extends HttpResponseAdaptor {

   protected float qualityLevel = (float) 0.1;

   public ReduceJpeg(AdaptorWindow window, String parameter) {
      super(window, parameter);

      if (parameter != null) {
         try {
            qualityLevel = Float.parseFloat(parameter);
         } catch (NumberFormatException e) {
            // just use the default value
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.WARNING, 
                             "WARNING: ReduceJpeg failed to parse " + 
                             "float parameter '" + parameter + "'");
            }
         }
      }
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
      contentLength = reduceJpegQuality(window, currentPos, contentLength, 
                                                               qualityLevel);

      header.replaceHeaderValue("Content-Length", "" + contentLength);

      writeHeaders();
      forwardContent(contentLength);
   }

   static int reduceJpegQuality(AdaptorWindow window, 
                                DataAccessPointer currentPos, 
                                int contentLength, float qualityLevel) {
      WindowInputStream is = new WindowInputStream(window, 
                                           currentPos, contentLength);
      WindowOutputStream os = new WindowOutputStream(is);
      os.setSupressFlush(true);
      os.setAutoFlush(false);

      try {
System.out.println("Decoding image");
         JPEGImageDecoder decoder = JPEGCodec.createJPEGDecoder(is);
         BufferedImage image = decoder.decodeAsBufferedImage();

         is.close();

System.out.println("Encoding image (at low quality)");
         JPEGEncodeParam param = JPEGCodec.getDefaultJPEGEncodeParam(image);
         param.setQuality(qualityLevel, false);
         JPEGImageEncoder encoder = JPEGCodec.createJPEGEncoder(os, param);
         encoder.encode(image);

         os.close();

         return os.bytesWritten();
      } catch (IOException e) {
         throw new RuntimeException("Case not handled.");
      } catch (ImageFormatException e) {
         e.printStackTrace();
         throw new RuntimeException("Case not handled.");
      }
   }
}
