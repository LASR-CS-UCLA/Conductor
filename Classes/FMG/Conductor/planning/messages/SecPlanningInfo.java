package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;
import java.security.*;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.util.Recycler;

import FMG.Conductor.security.*;
import FMG.Conductor.security.Chain.*;

public class SecPlanningInfo extends PlanningMessage {
  private static final int NONE  = SecSpecifier.NONE;
  private static final int CHAIN = SecSpecifier.CERT_CHAIN;
  private static final int X509  = SecSpecifier.CERT_X509;

   private static Recycler recycler = new Recycler(SecPlanningInfo.class);

   private SecSpecifier ss;
   private Object spidata;  // !!!!!!!

   public static SecPlanningInfo getNewMessage(ConnID connID, PlanningInfo pi, 
					       SecurityBox sbox  ) {
      SecPlanningInfo m = (SecPlanningInfo) recycler.getOne();
      m.initMessage(connID, pi, sbox);
      return m;
   }

   public static SecPlanningInfo getNewMessage(DataInputStream is) 
                                                     throws IOException {
      SecPlanningInfo m = (SecPlanningInfo) recycler.getOne();
      // ss = new SecSpecifier();
      m.receiveSelf(is);
      return m;
   }

   protected void initMessage(ConnID connID, PlanningInfo pi, SecurityBox sbox) {
      initMessage(connID);
      this.ss = new SecSpecifier(sbox.getSecSpecifier());
      //  Init field[spidata];
      int x = ss.getAuthStrategy();
      if ( x == NONE ) {
	// Just a PlanningInfo Object
	spidata = new PlanningInfo(pi);  // Or just spidata = (Object)pi;
      } else if ( x == CHAIN ) {
	spidata = new SPIdata_Chain(pi, sbox);
      } else
	System.err.println("SecPlannningInfo.initMessage(): Not implemented");

   }
  
   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);
      ss = new SecSpecifier();
      ss.readSelf(is);
      Debug.println(4, "[SecPlanningInfo] receiveSelf()-> "+ ss.toString());
      int x = ss.getAuthStrategy();
      if ( x == NONE ) {
	// Just a PlanningInfo Object
	spidata = new PlanningInfo(is);
      } else if ( x == CHAIN ) {
	spidata = new SPIdata_Chain(is);
      } else
	System.err.println("SecPlannningInfo.initMessage() for strategy "
			   + x + " Not implemented");
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      ss.writeSelf(os);
      int x = ss.getAuthStrategy();
      if ( x == NONE ) {
	((PlanningInfo)spidata).writeSelf(os);
      } else if ( x== CHAIN) {
	((SPIdata_Chain)spidata).writeSelf(os);
      } else
	System.err.println("SecPlannningInfo.writeSelf() for the strategy not implemented");
   }

   public String toString() {
       //     return "SecPlanningInfo(" + ss.toString() +
       //     spidata.toString() + ")";
       return "SecPlanningInfo(...)";
   }

  public SecSpecifier getSecSpecifier() { return ss; }

  public PlanningInfo getPlanningInfo() {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      return (PlanningInfo)spidata;
    } else if ( x== CHAIN) {
      return ((SPIdata_Chain)spidata).getPlanningInfo();
    } else {
      System.err.println("SecPlannningInfo.getInetAddress(): Not implemented");
      System.exit(1);
      return null;
    }
  }
  
  public InetAddress getInetAddress() {
      int x = ss.getAuthStrategy();
      if ( x == NONE ) {
	return ((PlanningInfo)spidata).node.getAddress();
      } else if ( x == CHAIN ) {
	return ((SPIdata_Chain)spidata).getInetAddress();
      } else {
	System.err.println("SecPlannningInfo.getInetAddress(): Not implemented");
	System.exit(1);
	return null;
      }
  }
    
  public Authenticator getAuthenticator() {
    int x = ss.getAuthStrategy();
    if (x==NONE) {
      return null;
    } else if ( x == CHAIN ) {
      return ((SPIdata_Chain)spidata).getAuthenticator();
    } else {
      System.err.println("SecPlannningInfo.getAuthenticator(): Not implemented");
      System.exit(1);
      return null;
    }
  }
  
  public void update(SecSpecifier localSecSpecifier) {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      // No update needed;
      return;
    } else if ( x == CHAIN ) {
      ((SPIdata_Chain)spidata).update(localSecSpecifier);
    } else {
      System.err.println("SecPlannningInfo.update(): Not implemented");
      System.exit(1);
    }
  }
  
  public boolean verify(String sigName, PublicKey pkey) {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      // No update needed;
      return true;
    } else if ( x == CHAIN ) {
      return ((SPIdata_Chain)spidata).verify(sigName, pkey);
    } else {
      System.err.println("SecPlannningInfo.verify(): Not implemented");
      System.exit(1);
      return false;  // just for compilation purpose
    }
  }
  
}
