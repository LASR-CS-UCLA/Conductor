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
import java.lang.*;


class Adaptation {

    // "Problem" is basic hierarchy of adapters that are 
    // classified by the problems that they solve
    // say, compress data - COMPRESS, encrypt data - ENCRYPT
    public String Problem;
    // Adapter ID
    public String AdapterID;
    // Name of Particular part of the adapter 
    public String AdapterName;
    // Characteristics of data conversion adapters:
    // 0 - no, 1 - yes, 2 N/A
    // Unary/binary (binary presumes DO-UNDO operation)
    public int Unary;
    // Modifies data?
    public int Modifies;
    // Reduces or Enlarges the amount of data to what extent? 
    // (adapted new data / previous data)
    public float ReduceEnlargeData;
    //
    // FORMAT issues of data
    //
    // Format sensitive?
    public int FormatSensitive;
    // What format for input?
    public String FormatInput;
    // What format for output?
    public String FormatOutput;
    //
    // COMPRESSIBILITY: conventional binary compression 
    // through recoding og data
    //
    // Affects compressibility?
    public int AffectCompressibility;
    // Changes compressibility to what extent?
    // Compressibility  - compressed data/prev. data
    // that is why - 1 incompressibile data; 0 all data can be 
    // dropped.  Example: ChangeCompressibility= 0.5 to 1.0
    // data that could be compressed from 0.5 after the 
    // compression can not be compressed
    public float ChangeCompressibility;
    // 
    // LOSSY adaptations
    //
    // Lossy adaptation?
    public int Lossy;
    // Affects lossy format sensitive compressibility(yes/no)
    public int AffectsLFSCompressibility;
    // Changes lossy format sencitive compressibility to 
    // what extent?
    // Say after dropping color we can drop sound.  Then we 
    // can not drop anything anymore.
    public float ChangeLFSCompressibility;
    // Enlarge Secrecy as a characteristics of encryptors
    public int EnlargeSecrecy;
    // User or Adapter designer specific issues
    // Can adapter be moved?
    public int AdapterMoved;
    // Should adapter be spatially extended?
    public int AdapterSpatiallyExtended;
    // Can adapter be substituted by another one of the same
    // kind?
    public int AdapterSubstituted;
    
    // Characteristics of Network problems adapters
    // Looks for alternative path through polling other nodes?
    public int AlternativePathPolling;
    // Looks for alternative path using multiple routing tables?
    public int AlternativePathRoutingTable;
    // calculates link throughput by measuring RTT of a standard 
    // packet
    public int ThroughputRTT;
    // Pings or makes network traffic with special characteristics
    int PingAdapter;

    // Characteristics of cheduling adapters
    // Loaded by incoming message from a particular host
    public int LoadByHost;
    // Scheduled by some time in future
    public int ScheduledByTime;
    // Scheduled by incoming message from a particular host
    public int ScheduledByExternalMessage;
    // Scheduled by incoming message from the host where the 
    // adapter is located through some non-IP mechanism
    // (pipe, etc.)
    public int ScheduledByInternalMessage;

    // Characteristics of storage adapters
    // Multiusers?
    public int StorageAdapterMultiuser;
    // Prefetcher that loads data upon request from a host
    public int StorageAdapterPrefetcher;
    // Buffer
    public int Buffer;

    // Where adapter should be located?
    // In terms of "groups", say after filters, before distillers
    // Possible ambiguities must be resolved on probbilistic basis
    public String WhereAdapterLocatedAfter; 
    public String WhereAdapterLocatedBefore;
    // Resource of node that the adapter desires (CPU, Memory, HD);
    public ResourceNode AdapterDesires;
    public String Instruction;

    public Adaptation() {
	Problem=new String("");
	AdapterID=new String("");
	AdapterName=new String("");
	Unary=2;
	Modifies=2;
	ReduceEnlargeData=(float)2.0;
	FormatSensitive=2;
	FormatInput=new String("");
	FormatOutput=new String("");
	AffectCompressibility=2;
	ChangeCompressibility=(float)2.0;
	Lossy=2;
	AffectsLFSCompressibility=2;
	ChangeLFSCompressibility=(float)2.0;
	EnlargeSecrecy=1;
	AdapterMoved=2;
	AdapterSpatiallyExtended=2;
	AdapterSubstituted=2;
	AlternativePathPolling=2;
	AlternativePathRoutingTable=2;
	ThroughputRTT=2;
	PingAdapter=2;
	LoadByHost=2;
	ScheduledByTime=2;
	ScheduledByExternalMessage=2;
	ScheduledByInternalMessage=2;
	StorageAdapterMultiuser=2;
	StorageAdapterPrefetcher=2;
	WhereAdapterLocatedAfter=new String("");
	WhereAdapterLocatedBefore=new String("");
	AdapterDesires=new ResourceNode();
	Instruction=new String("");
    }

    public Adaptation(String PProblem,
		      String AdapterID,
		      int PUnary,
		      int PModifies,
		      float PReduceEnlargeData,
		      int PFormatSensitive,
		      String PFormatInput,
		      String PFormatOutput,
		      int PAffectCompressibility,
		      float PChangeCompressibility,
		      int PLossy,
		      int PAffectsLFSCompressibility,
		      float PChangeLFSCompressibility,
		      int PEnlargeSecrecy,
		      int PAdapterMoved,
		      int PAdapterSpatiallyExtended,
		      int PAdapterSubstituted,
		      int PAlternativePathPolling,
		      int PAlternativePathRoutingTable,
		      int PThroughputRTT,
		      int PPingAdapter,
		      int PLoadByHost,
		      int PScheduledByTime,
		      int PScheduledByExternalMessage,
		      int PScheduledByInternalMessage,
		      int PStorageAdapterMultiuser,
		      int PStorageAdapterPrefetcher,
		      int PBuffer,
		      String PWhereAdapterLocatedAfter, 
		      String PWhereAdapterLocatedBefore,
		      int CPUPower,
		      int Memory,
		      int HD) {
	Problem=new String(PProblem);
	Unary=PUnary;
	Modifies=PModifies;
	ReduceEnlargeData=PReduceEnlargeData;
	FormatSensitive=PFormatSensitive;
	FormatInput=PFormatInput;
	FormatOutput=PFormatOutput;
	AffectCompressibility=PAffectCompressibility;
	ChangeCompressibility=PChangeCompressibility;
	Lossy=PLossy;
	AffectsLFSCompressibility=PAffectsLFSCompressibility;
	ChangeLFSCompressibility=PChangeLFSCompressibility;
	EnlargeSecrecy=PEnlargeSecrecy;
	AdapterMoved=PAdapterMoved;
	AdapterSpatiallyExtended=PAdapterSpatiallyExtended;
	AdapterSubstituted=PAdapterSubstituted;
	AlternativePathPolling=PAlternativePathPolling;
	AlternativePathRoutingTable=PAlternativePathRoutingTable;
	ThroughputRTT=PThroughputRTT;
	PingAdapter=PPingAdapter;
	LoadByHost=PLoadByHost;
	ScheduledByTime=PScheduledByTime;
	ScheduledByExternalMessage=PScheduledByExternalMessage;
	ScheduledByInternalMessage=PScheduledByInternalMessage;
	StorageAdapterMultiuser=PStorageAdapterMultiuser;
	StorageAdapterPrefetcher=PStorageAdapterPrefetcher;
	Buffer=PBuffer;
	WhereAdapterLocatedAfter=PWhereAdapterLocatedAfter;
	WhereAdapterLocatedBefore=PWhereAdapterLocatedBefore;
	AdapterDesires=new ResourceNode(CPUPower, Memory, HD);
    }
    public Adaptation(Adaptation A) {

	Problem=new String(A.Problem);
	AdapterID=new String(A.AdapterID);
	AdapterName=new String(A.AdapterName);
	Unary=A.Unary;
	Modifies=A.Modifies;
	ReduceEnlargeData=A.ReduceEnlargeData;
	FormatSensitive=A.FormatSensitive;
	FormatInput=A.FormatInput;
	FormatOutput=A.FormatOutput;
	AffectCompressibility=A.AffectCompressibility;
	ChangeCompressibility=A.ChangeCompressibility;
	Lossy=A.Lossy;
	AffectsLFSCompressibility=A.AffectsLFSCompressibility;
	ChangeLFSCompressibility=A.ChangeLFSCompressibility;
	EnlargeSecrecy=A.EnlargeSecrecy;
	AdapterMoved=A.AdapterMoved;
	AdapterSpatiallyExtended=A.AdapterSpatiallyExtended;
	AdapterSubstituted=A.AdapterSubstituted;
	AlternativePathPolling=A.AlternativePathPolling;
	AlternativePathRoutingTable=A.AlternativePathRoutingTable;
	ThroughputRTT=A.ThroughputRTT;
	PingAdapter=A.PingAdapter;
	LoadByHost=A.LoadByHost;
	ScheduledByTime=A.ScheduledByTime;
	ScheduledByExternalMessage=A.ScheduledByExternalMessage;
	ScheduledByInternalMessage=A.ScheduledByInternalMessage;
	StorageAdapterMultiuser=A.StorageAdapterMultiuser;
	StorageAdapterPrefetcher=A.StorageAdapterPrefetcher;
	Buffer=A.Buffer;
	WhereAdapterLocatedAfter=new String(A.WhereAdapterLocatedAfter);
	WhereAdapterLocatedBefore=new String(A.WhereAdapterLocatedBefore);
	AdapterDesires=new ResourceNode(A.AdapterDesires);
	Instruction=new String(A.Instruction);
    }

    public String CalculateKey() {
	String Key; 
	Integer c=new Integer(0);
	Key=c.toString(Unary)+" "+
	    c.toString(Modifies)+" "+
	    c.toString(FormatSensitive)+" "+
	    c.toString(AffectCompressibility)+" "+
	    c.toString(Lossy)+" "+
	    c.toString(AffectsLFSCompressibility)+" "+
	    c.toString(AlternativePathPolling)+" "+
	    c.toString(AlternativePathRoutingTable)+" "+
	    c.toString(ThroughputRTT)+" "+
	    c.toString(PingAdapter)+" "+
	    c.toString(LoadByHost)+" "+
	    c.toString(ScheduledByTime)+" "+
	    c.toString(ScheduledByExternalMessage)+" "+
	    c.toString(ScheduledByInternalMessage)+" "+
	    c.toString(StorageAdapterMultiuser)+" "+
	    c.toString(StorageAdapterPrefetcher)+" "+
	    c.toString(Buffer);
	return Key;
    }

    
    public void AdaptationRead(DataInputStream inFile) {
	String line,l;
	int CPUPower=0;
	int Memory=0;
	int HD=0;
	Integer c=new Integer(0);
	try {
	    line = inFile.readLine();
	    if(line==null) {
		Problem=new String("EOF");
		return;
	    }

	    line = inFile.readLine();
	    //System.out.println("line "+line);
	    if(line.indexOf("Problem:")==0) {
		Problem=
		    line.substring(line.indexOf(":")+1,line.length());
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("AdapterID:")==0) {
		AdapterID=
		    line.substring(line.indexOf(":")+1,line.length());
	    }
	    AdapterName=new String("");
	      
	    line=inFile.readLine();
	    if(line.indexOf("Unary:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Unary=c.parseInt(l);
	    }

	    line=inFile.readLine();
	    if(line.indexOf("Modifies:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Modifies=c.parseInt(l);
	    }


	    line=inFile.readLine();
	    if(line.indexOf("ReduceEnlargeData:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ReduceEnlargeData=
		    (float)(Float.valueOf(l)).floatValue();
	    }


	    line=inFile.readLine();
	    if(line.indexOf("FormatSensitive:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		FormatSensitive=c.parseInt(l);
	    }

	    line=inFile.readLine();
	    if(line.indexOf("FormatInput:")==0) {
		FormatInput=
		    line.substring(line.indexOf(":")+1,line.length());
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("FormatOutput:")==0) {
		FormatOutput=
		    line.substring(line.indexOf(":")+1,line.length());
	    }


	    line=inFile.readLine();
	    if(line.indexOf("AffectCompressibility:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		AffectCompressibility=c.parseInt(l);
	    }

	    line=inFile.readLine();
	    if(line.indexOf("ChangeCompressibility:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ChangeCompressibility=
		    (float)(Float.valueOf(l)).floatValue();
	    }

	    line=inFile.readLine();
	    if(line.indexOf("Lossy:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Lossy=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("AffectsLFSCompressibility:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		AffectsLFSCompressibility=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("ChangeLFSCompressibility:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ChangeLFSCompressibility=
		    (float)(Float.valueOf(l)).floatValue();
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("EnlargeSecrecy:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		EnlargeSecrecy=c.parseInt(l);
	    }

	    line=inFile.readLine();
	    if(line.indexOf("AdapterMoved:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		AdapterMoved=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();//System.out.println("GGGG "+line);
	    if(line.indexOf("AdapterSpatiallyExtended:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		AdapterSpatiallyExtended=c.parseInt(l);
	    }
	    //System.out.println(AdapterSpatiallyExtended+" "+Problem);
	    
	    line=inFile.readLine();
	    if(line.indexOf("AdapterSubstituted:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		AdapterSubstituted=c.parseInt(l);
	    }
	    
	    
	    line=inFile.readLine();
	    if(line.indexOf("AlternativePathPolling:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		AlternativePathPolling=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("AlternativePathRouteTable:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		AlternativePathRoutingTable=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("TroughputRTT:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ThroughputRTT=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("PingAdapter:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		PingAdapter=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("LoadByHost:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		LoadByHost=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("ScheduledByTime:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ScheduledByTime=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("ScheduledByExternalMessage:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ScheduledByExternalMessage=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("ScheduledByInternalMessage:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		ScheduledByInternalMessage=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("StorageAdapterMultiuser:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		StorageAdapterMultiuser=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("StorageAdapterPrefetcher:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		StorageAdapterPrefetcher=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("Buffer:")==0) {
		l=
		    line.substring(line.indexOf(":")+1,line.length());
		Buffer=c.parseInt(l);
	    }
	    
	    line=inFile.readLine();
	    if(line.indexOf("WhereAdapterLocatedAfter:")==0) {
		WhereAdapterLocatedAfter=
		    line.substring(line.indexOf(":")+1,line.length());
	    }
	    line=inFile.readLine();
	    if(line.indexOf("WhereAdapterLocatedBefore:")==0) {
		WhereAdapterLocatedBefore=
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
	    AdapterDesires=new ResourceNode(CPUPower, Memory, HD);
	    Instruction=new String();
	} catch (IOException e) { 
	    System.out.println("IO is suffered ");
	}
    }
    public void Print() {
	  System.out.println("Adaptation************* ");
	  System.out.println("Problem:"+Problem);
	  System.out.println("AdapterID:"+AdapterID);
	  System.out.println("AdapterName:"+AdapterName);
	  System.out.println("Unary:"+Unary);
	  System.out.println("Modifies:"+Modifies);
	  System.out.println("ReduceEnlargeData:"+
			     ReduceEnlargeData);
	  System.out.println("FormatSensitive:"+FormatSensitive);
	  System.out.println("FormatInput:"+FormatInput);
	  System.out.println("FormatOutput:"+FormatOutput);
	  System.out.println("AffectCompressibility:"+
			     AffectCompressibility);
	  System.out.println("ChangeCompressibility:"+
			     ChangeCompressibility);
	  System.out.println("Lossy:"+Lossy);
	  System.out.println("AffectsLFSCompressibility:"+
			     AffectsLFSCompressibility);
	  System.out.println("ChangeLFSCompressibility:"+
			     ChangeLFSCompressibility);
	  System.out.println("EnlargeSecrecy:"+
			     EnlargeSecrecy);
	  System.out.println("AdapterMoved:"+AdapterMoved);
	  System.out.println("AdapterSpatiallyExtended:"+
			     AdapterSpatiallyExtended);
	  System.out.println("AdapterSubstituted:"+
			     AdapterSubstituted);
	  System.out.println("AlternativePathPolling:"+
			     AlternativePathPolling);
	  System.out.println("AlternativePathRouteTable:"+
			     AlternativePathRoutingTable);
	  System.out.println("TroughputRTT:"+ThroughputRTT);
	  System.out.println("PingAdapter:"+PingAdapter);
	  System.out.println("LoadByHost:"+LoadByHost);
	  System.out.println("ScheduledByTime:"+ScheduledByTime);
	  System.out.println("ScheduledByExternalMessage:"+
			     ScheduledByExternalMessage);
	  System.out.println("ScheduledByInternalMessage:"+
			     ScheduledByInternalMessage);
	  System.out.println("StorageAdapterMultiuser:"+
			     StorageAdapterMultiuser);
	  System.out.println("StorageAdapterPrefetcher:"+
			     StorageAdapterPrefetcher);
	  System.out.println("Buffer:"+Buffer);
	  System.out.println("WhereAdapterLocatedAfter:"+
			     WhereAdapterLocatedAfter);
	  System.out.println("WhereAdapterLocatedBefore:"+
			     WhereAdapterLocatedBefore);
	  System.out.print("Desired ");
	  AdapterDesires.Print();
	  System.out.println("Instruction:"+Instruction);
    }
    public void Location(String s,int CanAdapterMove) {
	AdapterMoved=CanAdapterMove;
	Instruction=s;
    } 
    public int extensible() {
	return AdapterSpatiallyExtended;
    }
    public void Name(String Name) {
	AdapterName=Name;
    }

    // public void Unary(int i) {
    //Unary=i;
    //}

    public String Part(int i) {
	String s=new String();
	StringTokenizer ST=new StringTokenizer(AdapterID);
	try {
	    for(int j=0;j<i;j++) {
		if(ST.hasMoreTokens()) {
		    s=new String(ST.nextToken());
		}
	    }
	} catch(NoSuchElementException e) {
	    System.out.println(e);
	}
	return s;
    }
}
