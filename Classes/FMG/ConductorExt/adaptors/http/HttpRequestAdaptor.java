package FMG.ConductorExt.adaptors.http;

import java.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public abstract class HttpRequestAdaptor extends HttpAdaptor {

   protected RequestLine requestLine;

   private class RequestLine extends Line {
      private String command;
      private String target;
      private String version;

      RequestLine(DataAccessPointer startPointer) throws AsyncEventException {
         super(startPointer);
      }

      public String getCommand() {
         if (command == null) {
            byte[] buf = getBytes();
            int firstSpace = Bytes.findWhitespace(buf, 0);

            command = new String(buf, 0, firstSpace);
         }
         return command;
      }

      // This code assumes that the target can have spaces, and the version
      // can not!
      public String getTarget() {
         if (target == null) {
            byte[] buf = getBytes();

            // find byte after first space
            int firstByte = Bytes.findNonWhitespace(buf, 
                                           Bytes.findWhitespace(buf, 0));

            // find byte before last space
            int lastByte = Bytes.revfindNonWhitespace(buf, 
                                 Bytes.revfindWhitespace(buf, buf.length - 1));

            target = new String(buf, firstByte, lastByte-firstByte+1);
         }
         return target;
      }

      // assumes that the version string cannot have a space in it
      public String getVersion() {
         if (version == null) {
            byte[] buf = getBytes();

            // find byte after last space
            int firstByte = Bytes.revfindWhitespace(buf, buf.length - 1) + 1;

            version = new String(buf, firstByte, buf.length - firstByte);
         }
         return version;
      }

      void cacheSelf() {
         getCommand();
         getTarget();
         getVersion();
      }
   }

   public HttpRequestAdaptor(AdaptorWindow window) {
      super(window);
   }

   protected DataAccessPointer readFirstLine(DataAccessPointer endOfPrevious)
                                                 throws AsyncEventException {
      // get request line
      requestLine = new RequestLine(endOfPrevious);

      firstLine = requestLine;

      return requestLine.getPostPointer();
   }

   protected void handleHttpFlow() {
      while (true) {
         try {
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.INFO,
                             instanceNum +
                             ": HttpRequestAdaptor: reading headers");
            }

            readHeaders();

            if (Debug.on) {
               Enumeration names = getHeaderNames();
               while (names.hasMoreElements()) {
                  String name = (String) names.nextElement();
                  Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO,
                                instanceNum + ": Header: " +
                                name + "=" + getHeaderValue(name));
               }

               Debug.println(Debug.ADAPTOR, Debug.INFO, instanceNum +
                             ": HttpRequestAdaptor: handling content");
            }

            handleRequest(requestLine.getTarget());
         } catch (OutputClosedException e) {
            Debug.println(Debug.ADAPTOR, Debug.INFO,
                          "HttpRequestAdaptor: output closed unexpectedly");
            return;
         } catch (InputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.contract();
            window.closeOutput();
            Debug.println(Debug.ADAPTOR, Debug.INFO,
                          "HttpRequestAdaptor: closed");
            return;
         } catch (PlanChangedException e) {
            throw new RuntimeException("Case not handled.");
         } catch (AsyncEventException e) {
             Debug.println(Debug.ADAPTOR, Debug.WARNING,
                           "Got an unexpected exception");
             return;
         }
      }
   }

   // default implementation, do nothing
   public void handleRequest(String url) {
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "HttpRequestAdaptor: Got request for " + url);
      }

      writeHeaders();
   }
}
