package FMG.Conductor.planning.topology;

import java.util.*;
import java.lang.*;
import java.lang.reflect.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.Conductor;
import FMG.Conductor.util.*;

/**
 * The PathTopology interface specifies the information that can be retrieved 
 * from pluggable topology modules.  A discovery algorithm could be built
 * on this interface, or simpler static topologies can also be implemented.
 *
 * @author Kevin Eustice (kfe@cs.ucla.edu)
 * @version $Revision: 1.1 $
 */

public class PathTopology {
    
    /** Who we are logically connected to */
    protected Vector neighbors; 
    /** The real source */
    protected NodeID src; 
    /** Real destination */
    protected NodeID dest;
    /** Nodes we report topology for */
    protected Vector forwardingNodes; 

    
    public static PathTopology createAndStart(NodeID sourceAddr, NodeID targetAddr) {
	
	PathTopology pathTopology = null;
	String pathTopologyName = Conductor.getProperty("PathTopologyClass");
	
	
	if (pathTopologyName == null) {
	    pathTopologyName = new String("FMG.Conductor.planning.topology.LinearPathTopology");
	} 
	
	try {
	    
	    Class[] parameterTypes = new Class[2];     //parameter types for 
	    //getConstructor
	    Object[] pathTopologyArgs = new Object[2]; //args to the constructor
	    
	    try {
		
		parameterTypes[0] = Class.forName("FMG.Conductor.comm.NodeID");
		parameterTypes[1] = Class.forName("FMG.Conductor.comm.NodeID");
		
		pathTopologyArgs[0] = sourceAddr;
		pathTopologyArgs[1] = targetAddr;
		
	    } catch (ClassNotFoundException cnfe) { 
		System.out.println("Failure loading FMG.Conductor.comm.NodeID");
		cnfe.printStackTrace();
		System.exit(1);
	    }
	    
	    
	    Class pathTopologyClass = Class.forName(pathTopologyName);
	    Constructor pathTopologyConstructor = pathTopologyClass.getConstructor(parameterTypes);
	    pathTopology = (PathTopology) pathTopologyConstructor.newInstance(pathTopologyArgs);
	    
	} catch (Exception e) {
	    System.out.println("Failure loading Path Topology class " + pathTopologyName);
	    
	    
	    
	}
	
	return pathTopology;
	
    }
    

    /** 
     * Default constructor -- set src and dest 
     **/

    public PathTopology(NodeID source, NodeID destination) {
	if(Debug.on) {
	    Debug.println("Started default PathTopology");
	}
	this.src = source;
	this.dest = destination;
	neighbors = new Vector(2);
	forwardingNodes = new Vector(1);
    }

    /** 
     * Set next node -- adds the specified node to the neighbors list 
     */
    public void addNext(NodeID n) {
	// add n to neighbors
	neighbors.addElement(n);
    }

    /** 
     * Set prev node  -- adds specified node to the neighbors list
     * while also defining it as a node who forwards through the local node.
     */
    public void addPrev(NodeID n) {
	// add n to neighbors
	// add n to forwardingNodes
	neighbors.addElement(n);
	forwardingNodes.addElement(n);
    }

    /** 
     *  This method returns the "server-side" nodes.  effectively,
     *  it returns {neighbors - forwardingNodes }
     */
        public NodeID[] getNext() {
	    
	    int vectorcap = neighbors.size();
	    int forwardingcap = forwardingNodes.size();
	    NodeID[] nodeArray  = new NodeID[vectorcap - forwardingcap];
	    int ctrarray = 0;

	    boolean isForward = false;

		for(int i = 0; i < vectorcap; i++) {
		    if(!forwardingNodes.contains(neighbors.elementAt(i)))
			nodeArray[ctrarray++] = (NodeID) neighbors.elementAt(i);
		    //assert(ctrarray < nodeArray.length);
		}
		return nodeArray;
	} 
	
    /** 
     * Return all forwarding nodes
     */
    public NodeID[] getPrev() { //"client" side
	NodeID nodeArray[] = new NodeID[forwardingNodes.size()];
	forwardingNodes.copyInto(nodeArray);
	return nodeArray;
    }
    
    /** 
     * getPRDest returns the nodes to forward Path Requests towards.  In the
     * linear network case, this is just the server.  In more complex nets
     * this will require some discovery/static configuration of 
     * the topology.   
     */
    public NodeID[] getPRDest() { return null; }


}
    


