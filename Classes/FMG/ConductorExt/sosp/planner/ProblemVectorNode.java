package FMG.Conductor.sosp;

import java.io.*;
import java.util.*;

import FMG.Conductor.comm.NodeID;

class ProblemVectorNode {
    public NodeID NodeIdentification; 
    // Address of the Node
    public String NodeIDN;
    // Node # in this session from left to right starting with 0
    public int NodeId;
    // Next neighbor, after adjacent link
    // This parameter is needed for the composition of the session
    // path of separate links and nodes
    public String NextNeighbor;
    // This is prev. Neighbor (we need to have both for the cases of asymetric 
    // distributions of adaptation for both directions
    public String PrevNeighbor;
    // Source or Destination? (yes/no)
    public int Source;
    public int Destination;
    // Link
    // throughput through the link (bps)
    public int Throughput;
    // Unsafty of link in # of attacks/ # of uses
    public float LinkUnsafety;
    // Errors in link # of errors/# of bits
    public float ErrorLink;
    // Does it need athentication from <address>?
    int Authentication;
    public String AddressAuthentication;
    
    // Node
    // Resources of Node to run adapters
    public ResourceNode RNode;
    // Aux counter of remained resources not taken yet
    public ResourceNode RestRNode;
    // Is it wireless machine?
    public int Wireless;
    
    // User's Data
    // Throughput desired by user's data
    public int ThroughputDesired;
    // Format that is desired on this node (i.e. B/W BITMAP 
    // if it is palmtop, etc.) 
    public String FormatDesired;
    // Incoming format
    public String FormatIncome;

    // Desired Adaptations (optional)
    //AdaptationVector AdaptationsDesired;
    public String AdaptationDesired;
    
    public ProblemVectorNode() {
	RNode=new ResourceNode();
	RestRNode=new ResourceNode();
    }

    public ProblemVectorNode(String PNodeIDN,
			     String PNextNeighbor,
			     String PPrevNeighbor,
			     int PSource,
			     int PDestination,
			     int PThroughput,
			     float PLinkUnsafety,
			     float PErrorLink,
			     int PAuthentication,
			     String PAddressAuthentication,
			     int CPUPower,
			     int Memory,
			     int HD,
			     int PWireless,
			     int PThroughputDesired,
			     String PFormatDesired,
			     String PFormatIncome,
			     String PAdaptationDesired) {
	NodeIDN=PNodeIDN;
	NextNeighbor=new String(PNextNeighbor);
	PrevNeighbor=new String(PPrevNeighbor);
	Source=PSource;
	Destination=PDestination;
	Throughput=PThroughput;
	LinkUnsafety=PLinkUnsafety;
	ErrorLink=PErrorLink;
	Authentication=PAuthentication;
	AddressAuthentication=PAddressAuthentication;
	RNode=new ResourceNode(CPUPower,Memory,HD);
	RestRNode=new ResourceNode(CPUPower,Memory,HD);
	Wireless=PWireless;
	ThroughputDesired=PThroughputDesired;
	FormatDesired=new String(PFormatDesired);
	FormatIncome=new String(PFormatIncome);
	AdaptationDesired=new String(PAdaptationDesired);
    }

    public ProblemVectorNode(String File, 
			     NodeID PN,
			     NodeID N, 
			     NodeID NN) {

	try {
	    DataInputStream inFile;
	    inFile = new DataInputStream(
		     new BufferedInputStream(
		     new FileInputStream("ProblemVector")));
	    ReadProblemVectorNode(inFile);
	} catch (IOException e) { 
	    System.out.println("IO is suffered ");
	}

	NodeIdentification=N;
	NodeIDN=N.toString();
	NextNeighbor=NN.toString();
	PrevNeighbor=PN.toString();
    }

    public void ReadProblemVectorNode(DataInputStream inFile) {
	String line,l;
	int CPUPower=0;
	int Memory=0;
	int HD=0;

	Integer c=new Integer(0);
	try {
	    line = inFile.readLine();
	    if(line==null) {
		NodeIDN=null;
		return;
	    }
	    
	    line = inFile.readLine();
	    //System.out.println("line "+line);
	    if(line.indexOf("NodeIDN:")==0) {
		NodeIDN=
		    new String(line.substring(line.indexOf(":")+1,line.length()));
	    }
	    line=inFile.readLine();
	    if(line.indexOf("NextNeighbor:")==0) {
		NextNeighbor=
		    new String(line.substring(line.indexOf(":")+1,line.length()));
	    }
	    line=inFile.readLine();
	    if(line.indexOf("PrevNeighbor:")==0) {
		PrevNeighbor=
		    new String(line.substring(line.indexOf(":")+1,line.length()));
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("Source:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Source=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("Destination:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Destination=c.parseInt(l);
	    }
	    line=inFile.readLine();
	    if(line.indexOf("Throughput:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Throughput=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("LinkUnsafety:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		LinkUnsafety=(float)(Float.valueOf(l)).floatValue();
	    }
	    line=inFile.readLine();
	    if(line.indexOf("ErrorLink:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ErrorLink=(float)(Float.valueOf(l)).floatValue();
	    }
	    line=inFile.readLine();
	    if(line.indexOf("Authentication:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Authentication=Integer.parseInt(l);
	    }

	    line=inFile.readLine();
	    if(line.indexOf("AddressAuthentication:")==0) {
		AddressAuthentication=
		    line.substring(line.indexOf(":")+1,line.length());
	    }
	    line=inFile.readLine();
	    if(line.indexOf("CPUPower:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		CPUPower=c.parseInt(l);
	    }
	    line=inFile.readLine();
	    if(line.indexOf("Memory:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Memory=c.parseInt(l);
	    }
	    line=inFile.readLine();
	    if(line.indexOf("HD:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		HD=c.parseInt(l);
	    }
	    RNode=new ResourceNode(CPUPower,Memory,HD);
	    RestRNode=new ResourceNode(CPUPower, Memory, HD);
	    line=inFile.readLine();
	    if(line.indexOf("Wireless:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Wireless=c.parseInt(l);
	    }
	    line=inFile.readLine();
	    if(line.indexOf("ThroughputDesired:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ThroughputDesired=c.parseInt(l);
	    }
	    line=inFile.readLine();
	    if(line.indexOf("FormatDesired:")==0) {
		FormatDesired=
		    new String(line.substring(line.indexOf(":")+1,line.length()));
	    }
	    line=inFile.readLine();
	    if(line.indexOf("FormatIncome:")==0) {
		FormatIncome=
		    new String(line.substring(line.indexOf(":")+1,line.length()));
	    }
	    line=inFile.readLine();//We read the list of desired Ad-ns.
	    //but so far it is not implemented yet
	} catch (IOException e) {
	    System.out.println("can't close file");
	}

	//	this.Print();
    }

    public void Print() {
	System.out.println("Problem:**********");
	System.out.println("NodeIDN:"+NodeIDN);
	System.out.println("NextNeighbor:"+NextNeighbor);
	System.out.println("PrevNeighbor:"+PrevNeighbor);
	System.out.println("Source:"+Source);
	System.out.println("Destination:"+Destination);
	System.out.println("Throughput:"+Throughput);
	System.out.println("LinkUnsafety:"+LinkUnsafety);
	System.out.println("ErrorLink:"+ErrorLink);
	System.out.println("Authentication:"+Authentication);
	System.out.println("AddressAuthentication:"+
			   Authentication);
	System.out.print("Available ");
	RNode.Print();
	System.out.print("Calculation Resources ");
	RestRNode.Print();
	System.out.println("Wireless:"+Wireless);
	System.out.println("ThroughputDesired:"+
			   ThroughputDesired);
	System.out.println("FormatDesired:"+FormatDesired);
	System.out.println("FormatIncome:"+FormatIncome);
    }

    public void ReturnResources(AdaptationEntity AE) {
	RestRNode.ReturnResources(AE);
    }
    public void TakeResources(AdaptationEntity AE) {
	RestRNode.TakeResources(AE);
    }

    public void sendSelf(DataOutputStream is) throws IOException {
    }

    public void receiveSelf(DataInputStream os) throws IOException {
    }
}
