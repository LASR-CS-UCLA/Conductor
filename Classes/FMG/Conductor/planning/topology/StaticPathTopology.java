package FMG.Conductor.planning.topology;

import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;


/**
 * StaticPathTopology is a static path topology creation module. 
 * This class uses an existing topology file to determine logical neighbors.
 * This information is communicated to neighboring nodes to build up a whole
 * view of the network topology.
 */

public class StaticPathTopology extends PathTopology {

    public StaticPathTopology(NodeID src, NodeID dest) {
	super(src,dest);
	System.out.println("Started StaticPathTopology");
    }





}
