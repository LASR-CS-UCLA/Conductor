package FMG.ConductorExt.adaptors.pop3;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public class Pop3MimeFilter extends Pop3ResponseAdaptor {

   protected class BoundaryFinder extends Line {

      byte[] target;
      boolean isEnd;

      public BoundaryFinder(DataAccessPointer currentPos, String target) 
                                                 throws AsyncEventException {
         this.target = target.getBytes();

         preP = new DataAccessPointer();
         postP = new DataAccessPointer();
         currentPos.insertPointer(postP);

         lookForNext();
      }

      public void lookForNext() throws AsyncEventException {
         while (true) {
            // move preP to after currentLine
            preP.removeSelf();
            postP.insertPointer(preP);

            len = findEndOfLine(postP);
            invalidateCache();

            byte[] buf = getBytes();
            int dataLen = len - 2;  // forget about /r/n

            if ((dataLen >= (target.length + 2)) &&
                (buf[0] == '-') && (buf[1] == '-') && 
                Bytes.areEqual(buf, 2, target, 0, target.length)) {
               if (dataLen == (target.length + 2)) {
                  isEnd = false;
                  return;
               }
               if ((dataLen == (target.length + 4)) && 
                   (buf[target.length + 2] == '-') &&
                   (buf[target.length + 3] == '-')) {
                  isEnd = true;
                  return;
               }
            }
            // not our boundary, keep looking
         }
      }

      public boolean isEnd() {
         return isEnd;
      }
   }

   public Pop3MimeFilter(AdaptorWindow window) {
      super(window);
   }

   protected void handleResponse(ReadOnlyRequest request,
                                 boolean isInitialHandshake)
                                                 throws AsyncEventException {
      if (! isInitialHandshake && response.successfulResult()) {

         String command = request.getCommand();
         if (command.equalsIgnoreCase("TOP") ||
             command.equalsIgnoreCase("RETR")) {

            // delineate entire message
            MultiLine data = new MultiLine(currentPos);

            // recursively handle message
            Header header = new Header(data.getPrePointer());
            handleMessagePart(header, data.getPostPointer());

            // write out the response line
            writeResponse();

            // move the current pointer to after the message
            currentPos.removeSelf();
            data.getPostPointer().insertPointer(currentPos);

            // clean up extra pointers
            data.getPostPointer().removeSelf();
            header.getPostPointer().removeSelf();

            // write out all data
            window.contract(currentPos);

System.out.println("Done with message");

            return;
         }
      }

      // if we didn't handle it above
      super.handleResponse(request, isInitialHandshake);
   }

   private String getBoundaryString(String contentType) {
      String lowerCT = contentType.toLowerCase();
      int boundaryStart = lowerCT.indexOf("boundary=");

      if (boundaryStart == -1) {
         throw new RuntimeException("multipart content type must specify " + 
                                    "boundary");
      }

      boundaryStart += 9;

      if (contentType.charAt(boundaryStart)== '"') {
         boundaryStart++;
      }

      int boundaryEnd = contentType.length() - 1;
      char finalChar = contentType.charAt(boundaryEnd);
      while ((finalChar == ' ') || (finalChar == '\t') || 
             (finalChar == '"') || (finalChar == '\r') || 
             (finalChar == '\n')) {
         finalChar = contentType.charAt(--boundaryEnd);
      }

      return contentType.substring(boundaryStart, boundaryEnd+1);
   }

   // override in sub-class to handle parts of other types
   protected void handleMessagePart(Header header, DataAccessPointer endP) 
                                               throws AsyncEventException {
      String contentType = header.getHeaderValue("Content-Type");

      if ((contentType != null) && 
          contentType.substring(0, 9).equalsIgnoreCase("multipart")) {
         handleMultiPart(getBoundaryString(contentType), header, endP);
      }
   }

   // override in sub-class for special handling of particular 
   // sub-types of multiplart (eg, multipart/alternative)
   protected void handleMultiPart(String boundaryStr, Header header, 
                                             DataAccessPointer endP) 
                                        throws AsyncEventException {
System.out.println("Handling multi-part attachment with boundary " + 
                                                          boundaryStr);
      BoundaryFinder nextBound = new BoundaryFinder(header.getPostPointer(), 
                                                    boundaryStr);
      BoundaryFinder prevBound;

      while (! nextBound.isEnd()) {
         prevBound = nextBound;
         nextBound = new BoundaryFinder(prevBound.getPostPointer(), 
                                                        boundaryStr);

         Header subHeader = new Header(prevBound.getPostPointer());
         handleMessagePart(subHeader, nextBound.getPrePointer());
         subHeader.getPostPointer().removeSelf();
      }
   }
}
