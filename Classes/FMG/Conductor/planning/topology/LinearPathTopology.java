package FMG.Conductor.planning.topology;

import java.util.*;
import java.lang.*;
import java.lang.reflect.*;



import FMG.Conductor.comm.*;
import FMG.Conductor.Conductor;
/**
 * The LinearPathTopology module containts the PathLogic for a linear path
 * topology -- where there are two neighbors (prev,next) and one
 * forwardingNode.
 * 
 * @author Kevin Eustice (kfe@cs.ucla.edu)
 * @version $Revision: 1.2 $
 */

public class LinearPathTopology extends PathTopology {

    public LinearPathTopology(NodeID src, NodeID dest) {
    super(src,dest);
    }

    /** 
     * getPRDest returns the nodes to forward Path Requests towards.  In the
     * linear network case, this is just the server.  In more complex nets
     * this will require some discovery/static configuration of 
     * the topology.   
     */
    public NodeID[] getPRDest() {
	
	NodeID[] tmp = {dest};
	return tmp;
    }     
    
}
