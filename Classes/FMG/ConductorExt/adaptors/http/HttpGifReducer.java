package FMG.Conductor.extensions.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;
import FMG.Conductor.extensions.adaptors.http.image.*;
import FMG.Conductor.extensions.adaptors.tools.*;

public class HttpGifReducer extends HttpResponseAdaptor {

   public HttpGifReducer(AdaptorWindow window) {
      super(window);
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "HttpGifReducer: reading headers");
      }

      try {
         readHeaders();
      } catch (AsyncEventException e) {
         throw new RuntimeException("Case not handled");
      }

      if (Debug.on) {
         Enumeration names = getHeaderNames();
         while (names.hasMoreElements()) {
            String name = (String) names.nextElement();
            Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO, "Header: " + name + 
                          "=" + getHeaderValue(name));
         }

         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "HttpGifReducer: handling content");
      }

      String contentType = getHeaderValue("Content-Type");
System.out.println("Content type is " + contentType);
      if (contentType == null) {
         writeHeaders();
         forwardContent();
      } else if (contentType.equals("image/gif")) {
         WindowInputStream in = new WindowInputStream(window, endOfHeaders);
         WindowOutputStream out = new WindowOutputStream(in);

         String contentLengthStr = getHeaderValue("Content-Length");
         if (contentLengthStr != null) {
            int newColorDepth=chooseColorDepth(contentLengthStr);
System.out.println("new color depth is " + newColorDepth);
            // process data
            processGif(in, out, newColorDepth);
            // set new content length
            replaceHeaderValue("Content-length", "" + out.bytesWritten());
            // write out all the data
            writeHeaders();
            window.contract();
         } else {
            writeHeaders();
            out.supressFlush(true);
            processGif(in, out, 2);
            window.contract();
         }
      } else {
         writeHeaders();
         forwardContent();
      }
   }

   protected void processGif(InputStream in, OutputStream out, int newDepth) {
      GifImageDecoder decoder = new GifImageDecoder(in);
      GifColorReduceFilter filter = new GifColorReduceFilter(decoder,newDepth);
      GifImageEncoder encoder = new GifImageEncoder(out);
      filter.setConsumer(encoder);
      decoder.setConsumer(filter);
      decoder.startProduction();
   }

   private int chooseColorDepth(String lengthStr) {
      try {
         int size = Integer.valueOf(lengthStr).intValue();

         if (size>10240) {
            return 2;
         } else if (size > 1024) {
            return 4;
         } else {
            return 8;
         }
      } catch ( NumberFormatException e ) {
         return 2;
      }
   }

   protected void forwardContent() {
      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DATA,
                             "NullAdaptor: moving " + len + " bytes");
            }
            window.contract(len);
         } catch (OutputClosedException e) {
            Debug.println(Debug.ADAPTOR, Debug.INFO, 
                          "HttpGifReducer: output closed unexpectedly");
            return;
         } catch (InputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.contract();
            window.closeOutput();
            Debug.println(Debug.ADAPTOR, Debug.INFO, 
                          "HttpGifReducer: closed");
            return;
         } catch (PlanChangedException e) {
             window.contract();
             window.advanceSwitchPlan();
         } catch (AsyncEventException e) {
             Debug.println(Debug.ADAPTOR, Debug.WARNING, 
                           "Got an unexpected exception");
             return;
         }
      }
   }
}
