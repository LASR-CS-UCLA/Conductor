package FMG.Conductor.planning.messages;

import java.io.*;
import java.net.*;
import java.security.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*;
import FMG.Conductor.util.*;

import FMG.Conductor.security.*;
import FMG.Conductor.security.Chain.*;

public class SecPlanDistro extends PlanningMessage {
  private static final int NONE  = SecSpecifier.NONE;
  private static final int CHAIN = SecSpecifier.CERT_CHAIN;
  private static final int X509  = SecSpecifier.CERT_X509;
  
  private static Recycler  recycler = new Recycler(SecPlanDistro.class);
  
  private SecSpecifier ss;
  private Object spddata;
  
  public static SecPlanDistro getNewMessage(ConnID connID, PlanDistro pd,
					    SecurityBox sbox) {
    SecPlanDistro m = (SecPlanDistro) recycler.getOne();
    m.initMessage(connID, pd, sbox);
    return m;
  }
  
  public static SecPlanDistro getNewMessage(DataInputStream is) throws IOException {
    SecPlanDistro m = (SecPlanDistro) recycler.getOne();
    //ss = new SecSpecifier();
    m.receiveSelf(is);
    return m;
  }
  
  protected void initMessage(ConnID connID, PlanDistro pd, SecurityBox sbox) {
    initMessage(connID);
    this.ss = new SecSpecifier(sbox.getSecSpecifier());
    //  Init field[spddata];
    int x = ss.getAuthStrategy();
    if ( x== NONE ) {
      spddata = (Object)pd;  // Is simple assignment okay?
    } else if ( x == CHAIN ) {
      spddata = new SPDdata_Chain(pd, sbox);
    } else {
      System.err.println("SecPlanDistro.receiveSelf(): Not implemented");
      System.exit(1);
    }
  }
  
  public void receiveSelf(DataInputStream is) throws IOException {
    super.receiveSelf(is);
    ss = new SecSpecifier();
    ss.readSelf(is);
    int x = ss.getAuthStrategy();
    if ( x== NONE ) {
      spddata = new PlanDistro(is);
    } else if ( x == CHAIN ) {
      spddata = new SPDdata_Chain(is);
    } else
      System.err.println("SecPlanDistro.receiveSelf() for strategy " + x +
			 "Not implemented");
  }
  
  public void sendSelf(DataOutputStream os) throws IOException {
    super.sendSelf(os);
    ss.writeSelf(os);
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      ((PlanDistro)spddata).writeSelf(os);
    } else if ( x == CHAIN ) {
      ((SPDdata_Chain)spddata).writeSelf(os);
    } else
      System.err.println("SecPlanDistro.writeSelf() for the strategy not implemented");
  }
  
  public String toString() {
      //    return "SecPlanDistro(" + ss.toString() + spddata.toString() +
      //    ")";
      return "SecPlanDistro(....)";
  }

  public PlanDistro getPlanDistro(boolean needVerification,
				  String  sigAlgName,
				  PublicKey pubKey) {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      // No update needed;
      return (PlanDistro)spddata;
    } else if ( x == CHAIN ) {
      return ((SPDdata_Chain)spddata).getPlanDistro(needVerification,
						    sigAlgName,
						    pubKey);
    } else {
      System.err.println("SecPlanDistro.getPlanDistro(): Not implemented");
      System.exit(1);
      return null;
    }
  }

  public boolean verifyStrategy(SecSpecifier ss, 
				String    sigAlgName,
				PublicKey endNodePubKey) {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      return true;
    } else if ( x == CHAIN ) {
      return ((SPDdata_Chain)spddata).verifyStrategy(ss, sigAlgName, endNodePubKey);
    } else {
      System.err.println("SecPlanDistro.verifyStrategy(): Not implemented");
      System.exit(1);
      return false;
    }
  }

  public InetAddress getEndNodeInetAddress() {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      return ((PlanDistro)spddata).getEndNodeInetAddress();
    } else if ( x == CHAIN ) {
      return ((SPDdata_Chain)spddata).getEndNodeInetAddress();
    } else {
      System.err.println("SecPlanDistro.getEndNodeInetAddress(): Not implemented");
      System.exit(1);
      return null;
    }
  }

  public Authenticator[] get_r_Authenticators() {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      return null;
    } else if ( x == CHAIN ) {
      return (Authenticator[])((SPDdata_Chain)spddata).get_r_Authenticators();
    } else {
      System.err.println("SecPlanDistro.get_r_Authenticators(): Not implemented");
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
      ((SPDdata_Chain)spddata).update(localSecSpecifier);
    } else
      System.err.println("SecPlanDistro.update(): Not implemented");
  }

  public Key findOwnSessionKey(String sigAlgName, PublicKey endNodePubKey, 
			       int rand, 
			       String cipAlgName, PrivateKey ownPrivKey) {
    int x = ss.getAuthStrategy();
    if ( x == NONE ) {
      return null;
    } else if ( x == CHAIN ) {
      Key ret;
      ret = ((SPDdata_Chain)spddata).findOwnSessionKey(sigAlgName,
							endNodePubKey, 
							rand, 
							cipAlgName, 
							ownPrivKey);
      if ( ret == null )
	Debug.println(1, "[SecPlanDistro] The session key is null!");
      else 
	Debug.println(1, "[SecPlanDistro] The session key generated");
      return ret;

    } else {
      System.err.println("SecPlanDistro.findOwnSessionKey(): Not implemented");
      System.exit(1);
      return null;
    }
  }

  
}
