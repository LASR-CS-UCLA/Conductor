package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class Group {
    String Problem;
    //******************************************************
    // Group is our artificial hierarchy of adapters that are 
    // classified by the groups of adapters as we see it
    // say, compress data - FILTER, DISZTILLER, COMPRESSOR
    public String Group;
    //+++++++++++++++++++++++++++++++++++++++++
    // Characteristics of data conversion adapters:
    // 0 - no, 1 - yes, 2 N/A
    // Unary/binary (binary presumes DO-UNDO operation)
    public int Unary;
    // Modifies data?
    public int Modifies;
    //+++++++++++++++++++++++++++++++++++++++++
    // FORMAT issues of data
    //
    // Format sensitive?
    public int FormatSensitive;

    //+++++++++++++++++++++++++++++++++++++++++
    // COMPRESSIBILITY: conventional binary compression 
    // through recoding of data
    //+++++++++++++++++++++++++++++++++++++++++
    // Affects compressibility?
    public int AffectCompressibility;
    //++++++++++++++++++++++++++++++++++++++++++
    // LOSSY adaptations
    //
    // Lossy adaptation?
    public int Lossy;
    // Affects lossy format sensitive compressibility(yes/no)
    public int AffectsLFSCompressibility;

    //*********************************************************
    // Characteristics of Network problems adapters
    // Looks for alternative path through polling other nodes?
    public int AlternativePathPolling;
    // Looks for alternative path using multiple routing tables?
    public int AlternativePathRoutingTable;
    // calculates link throughput by measuring RTT of a standard 
    // packet
    public int ThroughputRTT;
    // Pings or makes network traffic with special characteristics
    public int PingAdapter;

    // *********************************************************
    // Characteristics of scheduling adapters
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

    // ********************************************************
    // Characteristics of storage adapters
    // Multiusers?
    public int StorageAdapterMultiuser;
    // Pre-fetches and stores data from server upon the direct 
    // request of a client?
    public int StorageAdapterPrefetcher;
    // Buffer?
    public int StorageAdapterBuffer;

    public Group(){}
    public Group(String PProblem,
		 String PGroup,
		 int PUnary,
		 int PModifies,
		 int PFormatSensitive,
		 int PAffectCompressibility,
		 int PLossy,
		 int PAffectsLFSCompressibility,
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
		 int PStorageAdapterBuffer) {
	Problem=new String(PProblem);
	Group=new String(PGroup);
	Unary=PUnary;
	Modifies=PModifies;
	FormatSensitive=PFormatSensitive;
	AffectCompressibility=
	    PAffectCompressibility;
	Lossy=PLossy;
	AffectsLFSCompressibility=
	    PAffectsLFSCompressibility;
	AlternativePathPolling=
	    PAlternativePathPolling;
	AlternativePathRoutingTable=
	    PAlternativePathRoutingTable;
	ThroughputRTT=PThroughputRTT;
	PingAdapter=PPingAdapter;
	LoadByHost=PLoadByHost;
	ScheduledByTime=PScheduledByTime;
	ScheduledByExternalMessage=
	    PScheduledByExternalMessage;
	ScheduledByInternalMessage=
	    PScheduledByInternalMessage;
	StorageAdapterMultiuser=
	    PStorageAdapterMultiuser;
	StorageAdapterPrefetcher=
	    PStorageAdapterPrefetcher;
	StorageAdapterBuffer=PStorageAdapterBuffer;
    }

    public void Print() {
	  System.out.println("Group************* ");
	  System.out.println("Problem:"+Problem);
	  System.out.println("Group:"+Group);
	  System.out.println("Unary:"+Unary);
	  System.out.println("Modifies:"+Modifies);
	  System.out.println("FormatSensitive:"+FormatSensitive);
	  System.out.println("AffectCompressibility:"+
			     AffectCompressibility);
	  System.out.println("Lossy:"+Lossy);
	  System.out.println("AffectLFSCompressibility:"+
			     AffectsLFSCompressibility);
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
	  System.out.println("Buffer:"+StorageAdapterBuffer);
	}
 
}
