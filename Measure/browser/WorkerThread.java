import java.net.*;
import java.io.*;

public class WorkerThread extends Thread {

   JobQueue jobQueue;

   String currentJob = null;

   public WorkerThread(JobQueue jobQueue) {
      super();
      setDaemon(true);
      this.jobQueue = jobQueue;
   }

   public void run() {
      while (true) {
         currentJob = jobQueue.getJob();
         long startTime = System.currentTimeMillis();
         System.out.println(startTime + "(ms): Starting new job " + currentJob);
         int joblen = 0;

         try {
            joblen = handleJob(new URL(currentJob));
         } catch (MalformedURLException e) {
            System.out.println("Ignorning malformed URL: " + currentJob);
         } catch (IOException  e) {
            System.out.println("Error reading: " + currentJob);
         } finally {
            long endTime = System.currentTimeMillis();
            System.out.println(endTime + "(ms): Ending job " + 
                               currentJob + "(" + joblen + "bytes)");
            System.out.println("Job (" + currentJob + ") took " + 
                               (endTime - startTime) + "ms");
            jobQueue.jobComplete(currentJob);
         }
      }
   }

   protected int handleJob(URL url) throws IOException {
      URLConnection connection = url.openConnection();

      if (connection.getContentType().equals("text/html")) {
         return handleHTML(connection.getInputStream());
      } else {
         return handleOther(connection.getInputStream());
      }
   }

   protected int handleHTML(InputStream is) throws IOException {
      int bytesRead = 0;
      int bufferSize = 10240;
      byte[] buf = new byte[bufferSize];
      StringBuffer tag = new StringBuffer();
      boolean inTag = false;

      while (true) {
         int len = is.read(buf, 0, bufferSize);
         bytesRead += len;
         if (len < 0) {
            return bytesRead;  // EOF
         }

         for (int i = 0; i<len; i++) {
            if (inTag) {
               if (buf[i] == '>') {
                  inTag = false;
                  handleTag(tag.toString());
               } else {
                  tag.append((char) buf[i]);
               }
            } else {
               if (buf[i] == '<') {
                  tag.setLength(0);
                  inTag = true;
               }
            }
         }
      }
   }

   protected void handleTag(String tag) {
      String lower = tag.toLowerCase();
//System.out.println("handling tag: " + tag);

      if (lower.startsWith("frame ")) {

         // Deal with "<img src=" case
         String name = getAttribute(tag, "src");
         jobQueue.enqueueJob(makeURL(name));

      } else if (lower.startsWith("img ")) {
         // Deal with "img lowsrc=" case
         String name = getAttribute(tag, "lowsrc");
         jobQueue.enqueueJob(makeURL(name), true);

         // Deal with "<img src=" case
         name = getAttribute(tag, "src");
         jobQueue.enqueueJob(makeURL(name));

      } else if (lower.startsWith("body ")) {
         // Deal with "body background="
         String name = getAttribute(tag, "background");
         jobQueue.enqueueJob(makeURL(name));

      } else if (lower.startsWith("td ")) {
         // Deal with "td background="
         String name = getAttribute(tag, "background");
         jobQueue.enqueueJob(makeURL(name));
      }
// TODO: deal with applets!
   }

   protected String getAttribute(String tag, String attributeName) {
      String lower = tag.toLowerCase();

      int nameEnd;
      int nameStart = lower.indexOf(" " + attributeName + "=");

      if (nameStart == -1) {
         return null;
      }

      nameStart += attributeName.length() + 2;

      if (tag.charAt(nameStart) == '"') {
         nameStart++;
         nameEnd = tag.indexOf('"', nameStart + 1);
      } else {
         nameEnd = tag.indexOf(' ', nameStart + 1);
      }

      if (nameEnd == -1) {
         nameEnd = tag.length();
      }

      return tag.substring(nameStart, nameEnd);
   }

   protected String makeURL(String name) {
      if (name == null) {
         return null;
      }

      if (name.charAt(0) == '/') {               // starts with /
         int colonSlashSlashPos = currentJob.indexOf("://");
         if (colonSlashSlashPos == -1) {  //  assume file:/
            return "file:" + name;
         } else {
            int startLen = currentJob.indexOf("/", colonSlashSlashPos + 4) + 1;
            if (startLen == -1) {
               return currentJob + "/" + name;
            } else {
               return currentJob.substring(startLen) + name;
            }
         }
      } else {
         int firstColon = name.indexOf(":");
         int firstSlash = name.indexOf("/");

         if ((firstColon != -1) && (firstColon < firstSlash)) {  // full URL
            return name;
         } else {                                               // relative URL
            int lastSlash = currentJob.lastIndexOf("/");
            int lastDot = currentJob.lastIndexOf(".");
            if (lastDot < lastSlash) {
               // assume last element is a directory
               return currentJob + "/" + name;
            } else {
               // assume last element is a file
               return currentJob.substring(0, lastSlash + 1) + name;
            }
         }
      }
   }

   protected int handleOther(InputStream is) throws IOException {
      int bytesRead = 0;
      int bufferSize = 10240;
      byte[] buf = new byte[bufferSize];
      while (true) {
         int len = is.read(buf, 0, bufferSize);
         if (len < 0) {
            return bytesRead;
         }
         bytesRead += len;
      }
   }
}
