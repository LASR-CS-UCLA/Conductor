package FMG.Conductor.util;

import java.util.*;
import java.io.*;

/**
 * This class simplifies the loading of properties files.  It provides
 * some static methods for loading individual files.  An instance of
 * PropsLoader allows caching for files that may be read multiple times.
 * A default set of properties can be specified at creation time to be used
 * when the specified file is not found.
 *
 * Any loaded properties file can also include a property called 
 * <code>IncludeDefaults</code> which indicates another file to load
 * as the defaults for that properties file.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 */

public class PropsLoader {

   /** The list of files that are known to be unloadable */
   protected Hashlist badList = new Hashlist();

   /** 
    * Previously loaded properties indexed by the name of the file they 
    * were loaded from.
    */
   protected Hashtable cachedProps = new Hashtable();

   /**
    * The default properties to use if a properties file can't be loaded.  
    * Note that if this is null, an exception will be thrown on failures.
    */
   protected Properties defaultProps;

   /** Should we fix the quoted values of files read? */
   protected boolean fixQuotedValues = false;

   /** 
    * The name of the property in a loaded properties file whose value is the
    * name of another file to load that contains a set of default properties.
    */
   protected static final String DEFAULTS_PROP_NAME = "IncludeDefaults";

   /**
    * Read properties from a file with the given name.
    * @param name The name of the file to read.
    * @return A new properties object representing the contents of the file.
    * @exception java.io.IOException If an error occurs while reading the file.
    */
   public static Properties readProps(String name) throws IOException {
      return readProps(new File(name), false);
   }

   /**
    * Read properties from a file with the given name.  
    * Optionally, remove quotes from around quoted values.
    * @param name The name of the file to read.
    * @param fixQuotedValues Remove quotes from around quoted values.
    * @return A new properties object representing the contents of the file.
    * @exception java.io.IOException If an error occurs while reading the file.
    */
   public static Properties readProps(String name, boolean fixQuotedValues) 
                                                        throws IOException {
      return readProps(new File(name), fixQuotedValues);
   }

   /**
    * Read properties from a file specified by a file object.
    * @param name The file object representing the file to read.
    * @return A new properties object representing the contents of the file.
    * @exception java.io.IOException If an error occurs while reading the file.
    */
   public static Properties readProps(File f) throws IOException {
      return readProps(f, false);
   }

   /**
    * Read properties from a file specified by a file object.
    * Optionally, remove quotes from around quoted values.
    * @param f The file object representing the file to read.
    * @param fixQuotedValues Remove quotes from around quoted values.
    * @return A new properties object representing the contents of the file.
    * @exception java.io.IOException If an error occurs while reading the file.
    */
   public static Properties readProps(File f, boolean fixQuotedValues) 
                                                     throws IOException {
      ExtProperties props = doReadProps(f, fixQuotedValues);
      String defaults = (String) props.get(DEFAULTS_PROP_NAME);
      if (defaults != null) {
         props.setDefaults(readProps(new File(defaults), fixQuotedValues));
      }
      return props;
   }

   /**
    * Do the work of reading a properties file, but stop short of loading
    * any defaults specified in that file.
    * @param f The file object representing the file to read.
    * @param fixQuotedValues Remove quotes from around quoted values.
    * @return A new properties object representing the contents of the file.
    * @exception java.io.IOException If an error occurs while reading the file.
    */
   protected static ExtProperties doReadProps(File f, boolean fixQuotedValues)
                                                         throws IOException {
      ExtProperties props = new ExtProperties();
                                                
      props.load(new FileInputStream(f)); 

      if (fixQuotedValues) {
         fixQuotedValues(props);
      }

      return props;
   }

   /**
    * Look through the values in the given hashtable and remove any
    * quotation marks that surround them.
    * @param table The hashtable to fix.
    * @return No return value.
    */
   public static void fixQuotedValues(Hashtable table) {
      Enumeration keys = table.keys();
      while (keys.hasMoreElements()) {
         String k = (String) keys.nextElement();
         String val = (String) table.get(k); 

         int len = val.length();
      
         if ((len > 1) && 
             ( ((val.charAt(0) == '"') && (val.charAt(len-1) == '"')) ||
               ((val.charAt(0) == '\'') && (val.charAt(len-1) == '\''))
            )) {
            table.put(k, val.substring(1, len-1));
         }
      }
   }

   /**
    * Create a PropsLoader with no default value.  Note that this will cause
    * failures in calls to <code>getProps()</code> to throw an exception.
    * @param fixQuotedValues Should quotes be removed from all read values?
    */
   public PropsLoader(boolean fixQuotedValues) {
      this.fixQuotedValues = fixQuotedValues;
   }

   /**
    * Create a PropsLoader object and read the default set of properties
    * from the given file.
    * @param name The name of the file to load default properties from.
    * @param fixQuotedValues Should quotes be removed from all read values?
    * @exception java.io.IOException Thrown if there is a failure reading 
    *                                properties from the specified file.
    */
   public PropsLoader(String name, boolean fixQuotedValues) 
                                                    throws IOException {
      // don't fix quotes in this call to readProps(); it will be done soon
      this(readProps(name, false), fixQuotedValues);
   }

   /**
    * Create a PropsLoader object and read the default set of properties
    * from the given file object.
    * @param f The file object representing the file to load default 
    *          properties from.
    * @param fixQuotedValues Should quotes be removed from all read values?
    * @exception java.io.IOException Thrown if there is a failure reading 
    *                                properties from the specified file.
    */
   public PropsLoader(File f, boolean fixQuotedValues) throws IOException {
      // don't fix quotes in this call to readProps(); it will be done soon
      this(readProps(f, false), fixQuotedValues);
   }

   /**
    * Create a PropsLoader object and use the given properties as the
    * default set of properties.
    * @param p The default property set.
    * @param fixQuotedValues Should quotes be removed from all read values?
    */
   public PropsLoader(Properties p, boolean fixQuotedValues) {
      defaultProps = p;
      this.fixQuotedValues = fixQuotedValues;
      if (fixQuotedValues) {
         fixQuotedValues(defaultProps);
      }
   }

   /**
    * Obtain a set of properties from the given file.  If this file has
    * been read before, the cached copy of the file data will be read.
    * If the file cannot be read (perhaps because it doesn't exist),
    * the default property set will be returned instead.  If there is
    * no default property set, and the file cannot be read, an exception 
    * is thrown.
    * @param name The name of the file to read.
    * @return The properties from this file or the default properties.  
    *         <strong>Warning</strong>, the same object may be returned on 
    *         subsequent calls.
    */
   public Properties getProps(String name) throws IOException {
      if (badList.isElement(name)) {
         if (defaultProps == null) {
            throw new IOException("Previous read failure");
         }
         return defaultProps;
      }

      Properties props = (Properties) cachedProps.get(name);
      if (props == null) {
         try {
            props = doReadProps(new File(name), fixQuotedValues);

            String defaults = (String) props.get(DEFAULTS_PROP_NAME);
            if ((defaults != null) && (props instanceof ExtProperties)) {
               ((ExtProperties) props).setDefaults(getProps(defaults));
            }

            cachedProps.put(name, props);
         } catch (IOException e) {
            badList.addElement(name);
            if (defaultProps == null) {
               throw e;
            } else {
               props = defaultProps;
               cachedProps.put(name, props);
            }
         }
      }
      return props;
   }

   /**
    * Obtain a set of properties from the given file.  If this file has
    * been read before (based on file name), the cached copy of the file 
    * data will be read.  If the file cannot be read (perhaps because it 
    * doesn't exist), the default property set will be returned instead.  
    * If there is no default property set, and the file cannot be read, an 
    * exception is thrown.
    * @param f A file object representing the file to read.
    * @return The properties from this file or the default properties.  
    *         <strong>Warning</strong>, the same object may be returned on 
    *         subsequent calls.
    */
   public Properties getProps(File f) throws IOException {
      return getProps(f.getName());
   }

   /**
    * Obtain a refreshed copy of the properties stored in the named file.
    * Other than that no cached copy (positive or negative) will be used,
    * the semantics of this method is the same as <code>getProps()</code>.
    * @param name The name of the file to read.
    * @return The properties from this file or the default properties.  
    *         <strong>Warning</strong>, the same object may be returned on 
    *         subsequent calls.
    */
   public Properties refresh(String name) throws IOException {
      badList.removeElement(name);
      cachedProps.remove(name);
      return getProps(name);
   }

   /**
    * Obtain a refreshed copy of the properties stored in the file specified.
    * Other than that no cached copy (positive or negative) will be used,
    * the semantics of this method is the same as <code>getProps()</code>.
    * @param f A file object representing the file to read.
    * @return The properties from this file or the default properties.  
    *         <strong>Warning</strong>, the same object may be returned on 
    *         subsequent calls.
    */
   public Properties refresh(File f) throws IOException {
      return refresh(f.getName());
   }

   /**
    * Delete any cached information (both positive and negative).
    * @return No return value.
    */
   public void flushCaches() {
      badList.removeAllElements();

      Enumeration e = cachedProps.elements();
      while (e.hasMoreElements()) { 
         cachedProps.remove(e.nextElement());
      }
   }
}
