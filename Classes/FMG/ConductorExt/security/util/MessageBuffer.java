package FMG.ConductorExt.security.util;

import java.util.*;
import java.security.*;
import xjava.security.Cipher;

import FMG.Conductor.planning.messages.*;
import FMG.Conductor.comm.*;

import FMG.ConductorExt.security.*;
import FMG.ConductorExt.security.messages.*;

public class MessageBuffer {
    private Hashtable            buffer = new Hashtable();
    private NodeID               currentNode;

    private ExtensionSecurityBox sbox;

    public MessageBuffer(ExtensionSecurityBox sbox) {
	this.sbox = sbox;
    }

    public void setcurrentNode(PlanningMessage m) {
	if ( m instanceof PlanningInfo )
	    currentNode = ((PlanningInfo)m).node;
	else if ( m instanceof PlanDistro )
	    currentNode = sbox.targetNode();
    }

    synchronized public void put(PlanningMessage m) {
	Vector ml;

	ml = (Vector)buffer.get(currentNode);

	if ( ml == null ) {
	    ml = new Vector();
	    buffer.put(currentNode, ml);
	}

	ml.addElement(m);

	if ( m instanceof PlanningInfoSignInfo || m instanceof PlanDistroSignInfo )
	    notify();
    }

    synchronized public Enumeration releaseMsgs(NodeID node) {
	Vector ml;

	ml = (Vector)buffer.get(node);
	while ( ! allMsgsFromTheNodeRecved(ml)) {
	    try {
		wait();
	    } catch (InterruptedException ignore) {}
	    ml = (Vector)buffer.get(node);
	}

	return ml.elements();
    }

    synchronized public PlanningMessage releaseMsg(SignInfo si) {
	Vector      ml; 
	Enumeration list;

	if ( ! (si instanceof PlanDistroSignInfo) &&
	     ! (si instanceof KeyDistroSignInfo )    )
	    throw new RuntimeException("Type Error");

	ml = (Vector)buffer.get(currentNode);
	if ( ml == null )
	    return null;

	list = ml.elements();
	while ( list.hasMoreElements() ) {
	    PlanningMessage m = (PlanningMessage)list.nextElement();

	    if ( si instanceof PlanDistroSignInfo ) {
		if (m instanceof PlanDistro) {
		    ml.removeElement(m);
		    return m; // there is only one PlanDistro
		}
	    } else if ( si instanceof KeyDistroSignInfo ) {
		if ( m instanceof KeyDistro ) {
		    if (((KeyDistro)m).getNode().equals(NodeID.getNewLocalID())) {
			ml.removeElement(m);
			return m;
		    }
		}
	    }
	}

	return null;
    }

    /**
     * Try to release the last added PlanningInfo from the buffer, if the
     * message can be verified with the given signature. "Release" means
     * this message will be removed from the buffer and returned to the
     * caller.
     */

    synchronized public PlanningMessage releaseVerifiedMsg(SignInfo si) {
	Vector ml = (Vector)buffer.get(currentNode);
	PlanningMessage m = (PlanningMessage)ml.elementAt(ml.size()-1);
        PublicKey    pk = sbox.getVerifiedPublicKey(currentNode);

	if ( pk == null )
	    return null;

	if ( si.verify(m, sbox.getSignAlgo(), pk) ) {
	    //	release this message and return it;
	    ml.removeElement(m);
	    return m;
	} else {
	    return null;
	}
    }

    synchronized public Enumeration releaseAllVerifiedMsgsForPath() {
	NodeID node;
	Vector ml;
	PublicKey pk;
	PlanningInfo pi;
	SignInfo si;
	Vector allVerified = new Vector();

	Enumeration nodes = buffer.keys();
	while ( nodes.hasMoreElements() ) {
	    node = (NodeID)nodes.nextElement();
	    ml   = (Vector)buffer.remove(node);

	    // This is running on the planner, and ml should be either
	    // nothing or containing a PlanningInfo  and a SignInfo.
	    if ( ml.size() == 0 )
		continue;

	    pk = sbox.getVerifiedPublicKey(node);
	    pi = (PlanningInfo)ml.elementAt(0);
	    si = (SignInfo)ml.elementAt(1);
	    ml.removeAllElements();
	    if ( si.verify(pi, sbox.getSignAlgo(), pk) ) {
		allVerified.addElement(pi);
	    } else {
		pi.recycle();
	    }
	    si.recycle();
	}
	return allVerified.elements();
    }



    private boolean allMsgsFromTheNodeRecved(Vector ml) {
	PlanningMessage msg;

	if ( ml == null ||  ml.size() == 0 )
	    return false;

	msg = (PlanningMessage)ml.elementAt(ml.size()-1);
	return ( msg instanceof PlanningInfoSignInfo ||
		 msg instanceof PlanDistroSignInfo );
    }

}
