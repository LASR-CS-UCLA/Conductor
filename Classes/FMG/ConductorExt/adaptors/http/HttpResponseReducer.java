package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;
import FMG.Conductor.util.Direction;

import FMG.ConductorExt.adaptors.tools.*;

public class HttpResponseReducer extends HttpResponseAdaptor {

   public HttpResponseReducer(AdaptorWindow window) {
      super(window);
   }

   public void handleHttpFlow() {
      while (true) {
         try {
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.INFO, 
                             instanceNum + 
                             ": HttpResponseReducer: reading headers");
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
                             ": HttpResponseReducer: handling content");
            }

            String contentType = getHeaderValue("Content-Type");
            String contentEncoding = getHeaderValue("Content-Encoding");
System.out.println(instanceNum + ": Content type is " + contentType);

            if (contentType == null) {
System.out.println(instanceNum + ": No content");
               continue;
            }

            String contentLengthStr = getHeaderValue("Content-Length");
            int contentLength = (contentLengthStr == null ? 
                                      Integer.MAX_VALUE :
                                      Integer.parseInt(contentLengthStr));

            if (contentType.toLowerCase().startsWith("text/html") &&
                contentEncoding == null) {
System.out.println("Handling HTML");

               if (contentLengthStr == null) {
                  writeHeaders();
                  markHtmlTitle();
               } else {
                  contentLength += markHtmlTitle();
                  replaceHeaderValue("Content-Length", "" + contentLength);
                  writeHeaders();
               }

               forwardContent(contentLength);

            } else if (contentType.toLowerCase().startsWith("image/gif")) {
System.out.println("Handling GIF");
               writeHeaders();

               WindowInputStream is = new WindowInputStream(window, 
                                                    currentPos, contentLength);
               WindowOutputStream os = new WindowOutputStream(is);

// Eventually, we want to put code here to interpret the image and
// reduce it
               int len;
               byte[] buf = new byte[500];

               try {

                  while ((len = is.read(buf, 0, 500)) >= 0) {
                     os.write(buf, 0, len);
                     os.flush();
                  }

                  os.close();

               } catch (IOException e) {
                  throw new RuntimeException("Case not handled.");
               }

            } else {  // I don't know what it is, just forward it
System.out.println("Handling unknown data");
               writeHeaders();
               forwardContent(contentLength);
            }

System.out.println(instanceNum + ": Done with content");
         } catch (OutputClosedException e) {
            Debug.println(Debug.ADAPTOR, Debug.INFO, 
                          "HttpResponseReducer: output closed unexpectedly");
            return;
         } catch (InputClosedException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }
            window.contract();
            window.closeOutput();
            Debug.println(Debug.ADAPTOR, Debug.INFO, 
                          "HttpResponseReducer: closed");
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

   protected void forwardContent(int contentLen) throws AsyncEventException {
System.out.println("Forwarding no more than " + contentLen + 
                   " bytes of content");
      int availableBytes = window.countRemaining(currentPos);

      while (contentLen > 0) {
         if (availableBytes == 0) {
            availableBytes = window.expand();
         }
System.out.println("Got " + availableBytes + " bytes");

         if (contentLen < availableBytes) {
            availableBytes = contentLen;
         }

         contentLen -= availableBytes;
         
System.out.println("Advancing past " + availableBytes + " bytes");
         currentPos.advance(availableBytes);
System.out.println("Contracting window");
         window.contract(currentPos);
         availableBytes = 0;
      }
   }

   int markHtmlTitle() throws AsyncEventException {
      DataAccessPointer startP = new DataAccessPointer();
      DataAccessPointer endP = null;

      currentPos.insertPointer(startP);
System.out.println("Looking for title");

      try {
         advanceToTag(startP);
         while (! testTagName(startP, "title")) {
            if (testTagName(startP, "body")) {
System.out.println("Title not found");
               return 0;
            }
            startP.movePastByte((byte) '>');
            advanceToTag(startP);
         }
         startP.movePastByte((byte) '>');

         endP = new DataAccessPointer();
         startP.insertPointer(endP);

         advanceToTag(endP);
         while (! testTagName(endP, "/title")) {
            if (testTagName(endP, "body")) {
System.out.println("Title not found");
               return 0;
            }
            endP.movePastByte((byte) '>');
            advanceToTag(endP);
         }

System.out.println("Replacing Title");
         // at this point the title text is between startP and endP
// TODO: why did calling this method without a direction hang?
         int titleLen = startP.distanceTo(endP, Direction.up);
System.out.println("Original title len is " + titleLen);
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

   // assumes we're adjacent to the tag
   boolean testTagName(DataAccessPointer p, String name) 
                                                throws AsyncEventException {
      // ensure we know the case of the name
      name = name.toLowerCase();

      // ensure the tag is fully there
      int tagLen = p.distanceTo((byte) '>');
      if (tagLen == -1) {
         window.expand('>');
         tagLen = p.distanceTo((byte) '>');
         if (tagLen == -1) {
IOManager.dumpAllDatapaths();
            throw new RuntimeException("This shouldn't happen");
         }
      }
      tagLen--;       // don't include start bracket in lenth count

      // check the size
      if (name.length() > tagLen) {
         return false;
      }

      // convert the name to bytes
      byte[] nameBytes = name.getBytes();

      for (int i=0; i<nameBytes.length; i++) {
         if (nameBytes[i] != toLowerCase(p.getByte(i+1))) {
            return false;
         }
      }

      return true;
   }

   private byte toLowerCase(byte b) {
      if ((b >= 'A') && (b <= 'Z')) {
         b += (byte) 'a' - (byte) 'A';
         return b;
      } else {
         return b;
      }
   }

// TODO: it would be nice to constrain my movement to a given distance
// NOTE: can do this if we use expand() instead of expand(byte) and then
//       count bytes to make sure we don't go too far
   /*
    * advances to before the next tag
    */
   void advanceToTag(DataAccessPointer p) throws AsyncEventException {
      int len = p.moveToByte((byte) '<');
      if (len == -1) {
         window.expand('<');
         len = p.moveToByte((byte) '<');
         if (len == -1) {
            throw new RuntimeException("This shouldn't happen");
         }
      }
   }
}
