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
