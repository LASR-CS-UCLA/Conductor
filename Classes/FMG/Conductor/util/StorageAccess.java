package FMG.Conductor.util;

import java.io.*;

import FMG.Conductor.Conductor;

// intended for use by adaptors to get access to the filesystem
public final class StorageAccess {

   private static final String GLOBAL_WORKING_DIR = 
          Conductor.getFilenameProperty("GlobalWorkingDir", "/tmp/conductor");

   private static final String USER_WORKING_DIR_NAME = "conductor";

   private String authenticatedUser;

   private File workingDir;

   private File moduleDir;

   public static class ReadAccess {
      ReadAccess(InputStream is, String filename) {
         this.is = is;
         this.filename = filename;
      }

      public InputStream is;
      public String filename;
   }

   public static class WriteAccess {
      WriteAccess(OutputStream os, String filename) {
         this.os = os;
         this.filename = filename;
      }

      public OutputStream os;
      public String filename;
   }

   public StorageAccess(String moduleName) {
      setUnauthenticatedWorkingDir();
      moduleDir = getModuleDir(moduleName);
   }

   public StorageAccess(String username, String password, String moduleName) {
      authenticate(username, password);
      moduleDir = getModuleDir(moduleName);
   }

   // returns true iff authentication succeeded
   public boolean authenticate(String username, String password) {
      if ((username != null) && (password != null) && 
          ExternalInfo.verifyPassword(username, password)) {
         authenticatedUser = username;
         setAuthenticatedWorkingDir(username);
         return true;
      } else {
         authenticatedUser = null;
         setUnauthenticatedWorkingDir();
         return false;
      }
   }

   public String baseDir() {
      return moduleDir.getAbsolutePath();
   }

   private void setUnauthenticatedWorkingDir() {
      workingDir = new File(GLOBAL_WORKING_DIR + "/anonymous");
      workingDir.mkdirs();
      if (! workingDir.exists() || ! workingDir.isDirectory() || 
          ! workingDir.canWrite()) {
         // nowhere to write!
         workingDir = null;
      }
   }

   private void setAuthenticatedWorkingDir(String username) {
      String home = ExternalInfo.getUserHomedir(username);

      // look for the proper directory in the user's home
      File dir = new File(home, USER_WORKING_DIR_NAME);
      if (dir.exists() && dir.isDirectory() && dir.canWrite()) {
         workingDir = dir;
         return;
      }

      // if home is present, try to create a working directory in user's home
      File homeDir = new File(home);
      if (homeDir.exists() && homeDir.isDirectory() && homeDir.canWrite()) {
         workingDir = new File(homeDir, USER_WORKING_DIR_NAME);
         if (workingDir.mkdir()) {
            changeOwnership(workingDir.getAbsolutePath(), username);
            return;
         }
      }

      // look for user subdir in global area
      dir = new File(GLOBAL_WORKING_DIR, username);
      if (dir.exists() && dir.isDirectory() && dir.canWrite()) {
         workingDir = dir;
         return;
      }

      // create user subdir in global area
      dir = new File(GLOBAL_WORKING_DIR);
      dir.mkdirs();
      if (! dir.exists() || ! dir.isDirectory() || ! dir.canWrite()) {
         // no place to write files!
         workingDir = null;
         return;
      }
      workingDir = new File(dir, username);
      workingDir.mkdir();
      changeOwnership(workingDir.getAbsolutePath(), username);
   }

   public boolean isAuthenticated() {
      return (authenticatedUser != null);
   }

   public String authenticatedUser() {
      return authenticatedUser;
   }

   // allows user-allowed file system write only if a user is authenticated
   public WriteAccess writeFile(String filename) throws FileNotFoundException {
      if (isAuthenticated() && userCanWrite(authenticatedUser, filename)) {
         return new WriteAccess(new FileOutputStream(filename), filename);
      } else {
         return null;
      }
   }

   private File getModuleDir(String module) {
      // at this point, we assume workingDir is present and writable
      File moduleDir = new File(workingDir, module);
      if (! moduleDir.exists()) {
         if (! moduleDir.mkdir()) {
            return null;
         }
         if (isAuthenticated()) {
            if (! changeOwnership(moduleDir.getAbsolutePath(), 
                                  authenticatedUser)) {
               return null;
            }
         }
      }

      return moduleDir;
   }

   // allows user-allowed file system read only if a user is authenticated
   public ReadAccess readFile(String filename) throws FileNotFoundException {
      if (isAuthenticated() && userCanRead(authenticatedUser, filename)) {
         return new ReadAccess(new FileInputStream(filename), filename);
      } else {
         return null;
      }
   }

   public boolean workingFileExists(String filename) {
      File file = new File(moduleDir, filename);
      return file.exists();
   }

   public WriteAccess writeWorkingFile(String filename, 
                                       boolean allowOverwrite) {
      if ((! allowOverwrite) && workingFileExists(filename)) {
         return null;
      } else {
         return writeWorkingFile(filename);
      }
   }

   // write to Conductor's working directory
   // will use a user-specific path (in the user's home if possible) and be
   // chowned to the user if a user is authenticated
   public WriteAccess writeWorkingFile(String filename) {
      if (moduleDir == null) {
         return null;
      }

      File file = new File(moduleDir, filename);
      WriteAccess access;
      try {
         access = new WriteAccess(new FileOutputStream(file), 
                                  file.getAbsolutePath());
      } catch (FileNotFoundException e) {
         throw new RuntimeException("This shouldn't happen.");
      }

      if (isAuthenticated()) {
         changeOwnership(file.getAbsolutePath(), authenticatedUser);
      }

      return access;
   }

   // read from Conductor's working directory
   // will use a user-specific path (in the user's home if possible) and be
   // chowned to the user if a user is authenticated
   public ReadAccess readWorkingFile(String filename) 
                                         throws FileNotFoundException {
      if (moduleDir == null) {
         return null;
      }

      File file = new File(moduleDir, filename);
      ReadAccess access = new ReadAccess(new FileInputStream(file), 
                                         file.getAbsolutePath());

      return access;
   }

   // true if the file exists and the user can write it
   private static native boolean userCanRead(String username, 
                                             String filename);

   // true if the user could create or write the given file
   private static native boolean userCanWrite(String username,
                                              String filename);

   private static boolean changeOwnership(String filename, String username) {
      int uid = ExternalInfo.getUsersID(username);
      if (uid == -1) {
         return false;
      } else {
         return changeOwnership(filename, uid);
      }
   }

   private static native boolean changeOwnership(String filename, 
                                                 int uid);
}
