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

class GroupVector extends Hashtable {
    public GroupVector() {
      Group G;
      Integer c=new Integer(0);
      String Problem=new String();
      String Group=new String();
      int Unary=0;
      int Modifies=0;
      int FormatSensitive=0;
      int AffectsCompressibility=0;
      int Lossy=0;
      int AffectsLFSCompressibility=0;
      int ALternativePathPolling=0;
      int ALternativePathRouteTable=0;
      int ThroughputRTT=0;
      int PingAdapter=0;
      int LoadByHost=0;
      int ScheduledByTime=0;
      int ScheduledByExternalMessage=0;
      int ScheduledByInternalMessage=0;
      int StorageAdapterMultiuser=0;
      int StorageAdapterPrefetcher=0;
      int StorageAdapterBuffer=0;



      try {
	  DataInputStream inFile;
	  inFile = new DataInputStream(
		 new BufferedInputStream(
		 new FileInputStream("GroupVector")));

	  String line= new String();
	  String l;
	  //while((line = inFile.readLine())!=null) {
	  for(;;) {
	      line = inFile.readLine();
	      if(line==null || line.length()==0)break;
	      System.out.println("line "+line.length());
	      line = inFile.readLine();
	      System.out.println("line "+line);
	      if(line.indexOf("Problem:")==0) {
		  Problem=
		  line.substring(line.indexOf(":")+1,line.length());
	      }
	      
	      line=inFile.readLine();
	      if(line.indexOf("Group:")==0) {
		  Group=
		  line.substring(line.indexOf(":")+1,line.length());
	      }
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
	      if(line.indexOf("FormatSensitive:")==0) {
		  l=
		  line.substring(line.indexOf(":")+1,line.length());
		  FormatSensitive=c.parseInt(l);
	      }

	      line=inFile.readLine();
	      if(line.indexOf("AffectCompressibility:")==0) {
		  l=
		  line.substring(line.indexOf(":")+1,line.length());
		  AffectsCompressibility=c.parseInt(l);
	      }

	      line=inFile.readLine();
	      if(line.indexOf("Lossy:")==0) {
		  l=
		  line.substring(line.indexOf(":")+1,line.length());
		  Lossy=c.parseInt(l);
	      }

	      line=inFile.readLine();
	      if(line.indexOf("AffectLFSCompressibility:")==0) {
		  l=
		  line.substring(line.indexOf(":")+1,line.length());
		  AffectsLFSCompressibility=c.parseInt(l);
	      }

	      line=inFile.readLine();
	      if(line.indexOf("AlternativePathPolling:")==0) {
		  l=
		  line.substring(line.indexOf(":")+1,line.length());
		  ALternativePathPolling=c.parseInt(l);
	      }

	      line=inFile.readLine();
	      if(line.indexOf("AlternativePathRouteTable:")==0) {
		  l=
		  line.substring(line.indexOf(":")+1,line.length());
		  ALternativePathRouteTable=c.parseInt(l);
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
		  StorageAdapterBuffer=c.parseInt(l);
	      }
	 


	      G= new Group(Problem,
			   Group,
			   Unary,
			   Modifies,
			   FormatSensitive,
			   AffectsCompressibility,
			   Lossy,
			   AffectsLFSCompressibility,
			   ALternativePathPolling,
			   ALternativePathRouteTable,
			   ThroughputRTT,
			   PingAdapter,
			   LoadByHost,
			   ScheduledByTime,
			   ScheduledByExternalMessage,
			   ScheduledByInternalMessage,
			   StorageAdapterMultiuser,
			   StorageAdapterPrefetcher,
			   StorageAdapterBuffer);
	      String Key=Problem+" "+
		  c.toString(Unary)+" "+
		  c.toString(Modifies)+" "+
		  c.toString(FormatSensitive)+" "+
		  c.toString(AffectsCompressibility)+" "+
		  c.toString(Lossy)+" "+
		  c.toString(AffectsLFSCompressibility)+" "+
		  c.toString(ALternativePathPolling)+" "+
		  c.toString(ALternativePathRouteTable)+" "+
		  c.toString(ThroughputRTT)+" "+
		  c.toString(PingAdapter)+" "+
		  c.toString(LoadByHost)+" "+
		  c.toString(ScheduledByTime)+" "+
		  c.toString(ScheduledByExternalMessage)+" "+
		  c.toString(ScheduledByInternalMessage)+" "+
		  c.toString(StorageAdapterMultiuser)+" "+
		  c.toString(StorageAdapterPrefetcher)+" "+
		  c.toString(StorageAdapterBuffer);
	      this.put(Key,G);
	  }	
      } catch(IOException e) { 
	    System.out.println("IO is suffered ");
      } 
    }	

    public void Print() {

	Enumeration e = this.keys();
	while(e.hasMoreElements()) {
	    String s = (String) e.nextElement();
	    Group g=(Group)this.get(s);
	    System.out.println("Key  "+s);
	    g.Print();
	}
    }
}
