package FMG.ConductorExt.security.adaptors;

import java.security.*;
import xjava.security.Cipher;
import java.io.*;

import cryptix.provider.key.RawKey;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

public class DecryptAdaptor extends Adaptor {

   private static final String DEFAULT_KEYLABEL="DES";
   private static final String DEFAULT_MODE    ="CFB";

   DataAccessPointer pointer = new DataAccessPointer();

   Cipher cipher; 

   Key    key;

   public DecryptAdaptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO,
                       "[Decryptor] New DecryptAdaptor instantiated");
      }
   }

   public static String getKeyLabel(String parameters) {
      return EncryptAdaptor.getKeyLabel(parameters);
   }

   public static byte[] generateKey(String parameters) {
      return EncryptAdaptor.generateKey(parameters);
   }

   protected void initCipher() {
      key = getKey();

      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "[Decryptor] Got my key");
      }

      try {
	  cipher = Cipher.getInstance(getKeyLabel(null) + "/" + DEFAULT_MODE);
	  cipher.initDecrypt(key);
      } catch ( NoSuchAlgorithmException e ) {
	  throw new RuntimeException("No such algorithm as "+
				     getKeyLabel(null) + "/" + DEFAULT_MODE);
      } catch ( KeyException e ) {
	  throw new RuntimeException("KeyException in cipher initialization");
      }

      if ( Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.MOREINFO )) {
	 Debug.println("[Decryptor] Cipher Properties of this Decryptor:");
	 Debug.println("[Decryptor]       Algorithm:" + cipher.getAlgorithm());
	 Debug.println("[Decryptor]       Mode     :" + cipher.getMode());
	 Debug.println("[Decryptor]       Padding  :" + cipher.getPadding());
	 Debug.println("[Decryptor]       Provider :" + cipher.getProvider());
	 Debug.println("[Decryptor]       Blocksize:" + cipher.blockSize());
      }

   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "[Decryptor] (");
      }

      window.insertPointer(pointer);

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                             "[Decryptor] moving " + len + " bytes");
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
	  keyBytes =  (byte[])getStreamIAC().waitFor(getKeyLabel(null));
      } catch ( InterruptedException e ) {
	  throw new RuntimeException("Interrupted");
      } 

      if (Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.MOREINFO )) {
	  Debug.print("[Decryptor] Decryption key: ["+keyBytes.length +"|");
	  Debug.println(Debug.printableString(keyBytes, 0, keyBytes.length-1)+"]");
      }

      return new RawKey(getKeyLabel(null), keyBytes);
   }

   private void processWindow(int len) {
      byte[] in = new byte[len];
      byte[] out;

      pointer.getBytes(in, 0, 0, len);
      
      if (Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL)) {
	  Debug.print("[Decryptor] before decryption: ["+len+"|");
	  Debug.println(Debug.printableString(in , 0, len-1)+"]");
      }

      if (cipher == null) {
        initCipher();
      }

      out = cipher.crypt(in);

      if ( out.length != len )
	  throw new RuntimeException("Length change after decryption");

      if (Debug.on && (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL)) {
	  Debug.print("[Decryptor] after  decryption: ["+out.length+"|");
	  Debug.println(Debug.printableString(out, 0, out.length-1)+"]");
      }

      for (int i = 0; i<len; i++) {
         pointer.replaceByte(i, out[i]);
      }
      
      pointer.advance(out.length);
   }

}
