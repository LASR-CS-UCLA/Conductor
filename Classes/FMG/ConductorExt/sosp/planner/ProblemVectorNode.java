/*
 * Copyright (c) 2001 The Regents of the University of California.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 * 3. All advertising materials mentioning features or use of this software
 *    must display the following acknowledgement:
 *      This product includes software developed by the University of
 *      California, Los Angeles and its contributors.
 * 4. Neither the name of the University nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE REGENTS AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE REGENTS OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 */

package FMG.ConductorExt.sosp.planner;

import java.io.*;
import java.util.*;

import FMG.Conductor.comm.NodeID;

class ProblemVectorNode {
    public NodeID NodeIdentification; 
    // Address of the Node
    public String NodeIDN;
    // Node # in this session from left to right starting with 0
    //public int NodeId;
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

    public ProblemVectorNode(String File, NodeID NID) {

	try {
	    DataInputStream inFile;
	    inFile = new DataInputStream(
		     new BufferedInputStream(
		     new FileInputStream("ProblemVector")));
	    for(;;) {
		ReadProblemVectorNode(inFile);
		//this.Print();
		if(NodeIDN==null) {
		    System.out.println("Record not found! "+NID.toString());
		}
		if(NodeIDN.indexOf(NID.toString())==0) break;
	    }
	    inFile.close();
	} catch (IOException e) { 
	    System.out.println("IO is suffered ");
	}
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
	    if(line.indexOf("AdaptationDesired:")==0) {
		AdaptationDesired=
		    new String(line.substring(line.indexOf(":")+1,line.length()));
		//but so far it is not implemented yet
	    }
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
			   AddressAuthentication);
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
    public void addAddresses(NodeID PN,NodeID N,NodeID NN) {
	NodeIdentification=N;
	NodeIDN=N.toString();
	NextNeighbor=NN.toString();
	PrevNeighbor=PN.toString();
    }

    public void sendSelf(DataOutputStream is) throws IOException {
	String str=new String();
	byte[] buf;
	is.writeInt(Source);
	//public int Destination;
	is.writeInt(Destination);
	//public int Throughput;
	is.writeInt(Throughput);
	//public float LinkUnsafety;
	is.writeFloat(LinkUnsafety);
	//public float ErrorLink;
	is.writeFloat(ErrorLink);
	//int Authentication;
	is.writeInt(Authentication);
	//public String AddressAuthentication;
	str=AddressAuthentication;
	buf=new byte[str.length()];
	str.getBytes(0,str.length(),buf,0);
	is.writeInt(str.length());
	is.write(buf);
	//public ResourceNode RNode;
	RNode.sendSelf(is);
	//public ResourceNode RestRNode;
	//public int Wireless;
	is.writeInt(Wireless);
	//public int ThroughputDesired;
	is.writeInt(ThroughputDesired);
	//public String FormatDesired;
	str=FormatDesired;
	buf=new byte[str.length()];
	str.getBytes(0,str.length(),buf,0);
	is.writeInt(str.length());
	is.write(buf);
	//public String FormatIncome;
	str=FormatIncome;
	buf=new byte[str.length()];
	str.getBytes(0,str.length(),buf,0);
	is.writeInt(str.length());
	is.write(buf);
	//public String AdaptationDesired;
	str=AdaptationDesired;
	buf=new byte[str.length()];
	str.getBytes(0,str.length(),buf,0);
	is.writeInt(str.length());
	is.write(buf);
	//this.Print();
    }

    public void receiveSelf(DataInputStream os) throws IOException {
	int n_bytes=0;
	byte[] buf=new byte[1000];
	Source=os.readInt();
	//public int Destination;
	Destination=os.readInt();
	//public int Throughput;
	Throughput=os.readInt();
	//public float LinkUnsafety;
	LinkUnsafety=os.readFloat();
	//public float ErrorLink;
	ErrorLink=os.readFloat();
	//int Authentication;
	Authentication=os.readInt();
	//public String AddressAuthentication;
	n_bytes=os.readInt();
	os.readFully(buf,0,n_bytes);
	AddressAuthentication=new String(buf,0,0,n_bytes);
	//public ResourceNode RNode;
	RNode.receiveSelf(os);
	//public ResourceNode RestRNode;
	RestRNode=new ResourceNode(RNode);
	//public int Wireless;
	Wireless=os.readInt();
	//public int ThroughputDesired;
	ThroughputDesired=os.readInt();
	//public String FormatDesired;
	n_bytes=os.readInt();
	os.readFully(buf,0,n_bytes);
	FormatDesired=new String(buf,0,0,n_bytes);
	//public String FormatIncome;
	n_bytes=os.readInt();
	os.readFully(buf,0,n_bytes);
	FormatIncome=new String(buf,0,0,n_bytes);
	//public String AdaptationDesired;
	n_bytes=os.readInt();
	os.readFully(buf,0,n_bytes);
	AdaptationDesired=new String(buf,0,0,n_bytes);
    }
}
