package FMG.ConductorExt.security.adaptors;

import java.security.*;
import xjava.security.Cipher;
import xjava.security.KeyGenerator;
import java.io.*;

import cryptix.provider.key.RawKey;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class EncryptAdaptor extends Adaptor {

   private static final String DEFAULT_KEYLABEL="DES";
   private static final String DEFAULT_MODE    ="CFB";

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   DataAccessPointer pointer = new DataAccessPointer();

   Cipher cipher; 

   Key    key;

   char e;

   public EncryptAdaptor(AdaptorWindow window) {
      super(window);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "[Encryptor] New EncryptAdaptor instantiated");

         if (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL) {
            e = echochars[(instances++) % echochars.length];
         }
      }

      key = getKey();

      try {
	  cipher = Cipher.getInstance(getKeyLabel() + "/" + DEFAULT_MODE);
	  cipher.initEncrypt(key);
      } catch ( NoSuchAlgorithmException e ) {
	  throw new RuntimeException("No such algorithm as "+
				     getKeyLabel() + "/" + DEFAULT_MODE);
      } catch ( KeyException e ) {
	  throw new RuntimeException("KeyException in cipher initialization");
      }
   }

   //TODO: make this configurable
   public static String getKeyLabel() {
      return DEFAULT_KEYLABEL;
   }

   public static byte[] generateKey() {
      KeyGenerator keygen= null;
      
      try {
         SecureRandom rand = new SecureRandom();
	 keygen = KeyGenerator.getInstance(getKeyLabel());
	 keygen.initialize(rand);
      } catch ( Exception e ) {
	 System.out.println("Key generator initialization failed" + "[" + e + "]");
	 System.exit(1);
      }
      
      return keygen.generateKey().getEncoded();
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "[Encryptor] (");
      }

      window.insertPointer(pointer);

      if ( Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.MOREINFO )) {
	 Debug.println("[Encryptor] Cipher Properties of this Encryptor:");
	 Debug.println("[Encryptor]       Algorithm:" + cipher.getAlgorithm());
	 Debug.println("[Encryptor]       Mode     :" + cipher.getMode());
	 Debug.println("[Encryptor]       Padding  :" + cipher.getPadding());
	 Debug.println("[Encryptor]       Provider :" + cipher.getProvider());
	 Debug.println("[Encryptor]       Blocksize:" + cipher.blockSize());
      }

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                             "[Encryptor] moving " + len + " bytes");
            }
            processWindow(len);
            window.contract(pointer);
         } catch (InputClosedException e) {
            if (window.size() != 0) {
               Debug.println(this + 
                             " WARNING: shutting down with non-empty window");
            }

            pointer.removeSelf();
            window.contract();
            window.closeOutput();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.INFO, 
                             this + " input closed");
            }
            return;
         } catch (OutputClosedException e) {
            if (window.size() != 0) {
               Debug.println(this + 
                             " WARNING: shutting down with non-empty window");
            }

            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.INFO, 
                             this + " output closed");
            }
            window.closeInput();
            return;
         } catch (PlanChangedException e) {
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.INFO, 
                             this + " plan changed");
            }
            pointer.removeSelf();
            window.contract();
            window.advanceSwitchPlan();
            window.insertPointer(pointer);
         } catch (AsyncEventException e) {
            throw new RuntimeException("Case not handled");
         }
      }
   }

   private Key getKey() {
       return getRawKey();
   }

   private Key getRawKey() {
      byte[] keyBytes;

      try {
	  keyBytes =  (byte[])getStreamIAC().waitFor(getKeyLabel());
      } catch ( InterruptedException e ) {
	  throw new RuntimeException("Interrupted");
      } 

      if ( Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.MOREINFO )) {
	  Debug.print("[Encryptor] Encryption key: ["+keyBytes.length +"|");
	  Debug.println(Debug.printableString(keyBytes, 0, keyBytes.length-1)+"]");
      }
      
      return new RawKey(getKeyLabel(), keyBytes);
   }

   private void processWindow(int len) {
      byte[] in = new byte[len];
      byte[] out;

      pointer.getBytes(in, 0, 0, len);
      
      if (Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL)) {
	  Debug.print("[Encryptor] before encryption: ["+len+"|");
	  Debug.println(Debug.printableString(in , 0, len-1)+"]");
      }

      out = cipher.crypt(in);

      if ( out.length != len )
	  throw new RuntimeException("Length change after encryption");

      if (Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL)) {
	  Debug.print("[Encryptor] after  encryption: ["+out.length+"|");
	  Debug.println(Debug.printableString(out, 0, out.length-1)+"]");
      }

//      pointer.replaceBytes(out, 0, out.length, 0, len);
      for (int i=0; i<len; i++) {
         pointer.replaceByte(i, out[i]);
      }
      
      pointer.advance(out.length);
   }

}
