package FMG.ConductorExt.adaptors.pop3;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public class Pop3MimeFilter extends Pop3ResponseAdaptor {

   protected class BoundaryFinder extends Line {

      boolean isEnd;

      public BoundaryFinder(DataAccessPointer currentPos, String target) 
                                                 throws AsyncEventException {

         preP = new DataAccessPointer();
         currentPos.insertPointer(preP);

         lookForNext(target.getBytes());

         postP = new DataAccessPointer();
         preP.insertPointer(postP);

         len = findEndOfLine(postP);
      }

      // more preP until it's before the desired boundary
      // NOTE: this assumes all data is present
      protected void lookForNext(byte[] target) throws AsyncEventException {
         byte[] buf = new byte[target.length];
         while (true) {
            if ((preP.getByte(0) == '-') && (preP.getByte(1) == '-')) {
               // possible boundary
               preP.getBytes(buf, 0, 2, target.length);
               if (Bytes.areEqual(buf, 0, target, 0, target.length)) {
                  // definate boundary
                  if ((preP.getByte(target.length + 2) == '-') &&
                      (preP.getByte(target.length + 3) == '-')) {
                     // end boundary
                     isEnd = true;
                  }
                  return;
               }
            }
            preP.movePastByte((byte) '\n');
         }
      }

      public boolean isEnd() {
         return isEnd;
      }

      public void removeSelf() {
         preP.removeSelf();
         postP.removeSelf();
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
System.out.println("Got the entire message");

            // recursively handle message
            Header header = new Header(data.getPrePointer());
            handleMessagePart(header, data.getPostPointer());
            header.removeSelf();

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
         subHeader.removeSelf();
         prevBound.removeSelf();
      }
      nextBound.removeSelf();
   }
}
