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

public class Exeplan1 {
    private VectorOfStacks VOS;
    public VectorAdaptationStack VAS;
    private RulesOrder RulesO;
    public Exeplan1(VectorOfStacks AV, ProblemVector PV) {

	VAS=new VectorAdaptationStack();
	VOS=new VectorOfStacks();
	RulesO=new RulesOrder("RulesOrder1");

	for(int i=0;i<AV.size();i++) {
	    AdapterEntityStack AES=(AdapterEntityStack)AV.elementAt(i);
	    for(int j=0;j<AES.size();j++) {
		AdaptationEntity AE=(AdaptationEntity)AES.elementAt(j);
		//		System.out.println("<<<<<<<<<<<<<<<<<<<");VOS.Print();
		Resolve(AE,PV,i);
	    }
	}
	ResolveExtend(PV);
	//System.out.println(":::::::::::::::::::");VOS.Print();
	VAS=ConvertEntityToAdapter(PV.size());
	
    }
    
    private void Resolve(AdaptationEntity AE, 
			 ProblemVector PV, 
			 int nlink) {
	//AE.Print();
	//PV.Print();
	if(VOS.size()==0) {

	    AdaptationEntity Ae=new AdaptationEntity(AE);
	    if(nlink==0) {
		AdapterEntityStack AES=new AdapterEntityStack();
		AES.addElement(new AdaptationEntity(AE));
		PV.FixResource(AE,nlink);
		VOS.addElement(AES);
	    } else {
		if(AE.Extensible()==1) {
		    for(int i=0;i<nlink;i++) {
			if(CheckResource(AE,PV,i)==1) {
			    Ae.ChangeStart(i);
			    PV.FixResource(AE,i);
			    break;
			}
		    }
		}
		AdapterEntityStack AES=new AdapterEntityStack();
		AES.addElement(Ae);
		VOS.addElement(AES);
	    }
	} else {
	    int flag=0;
	    int FLAG=0;
	    for(int i=0;i<VOS.size();i++) {
		
		AdapterEntityStack aes=(AdapterEntityStack)VOS.elementAt(i);
		AdaptationEntity ae=(AdaptationEntity)aes.lastElement();
		AdaptationEntity Ae=new AdaptationEntity(AE);
		//System.out.println("AAAAAAAAAAAAAAAAAA");Ae.Print();
		//System.out.println("BBBBBBBBBBBBBBBBB");ae.Print();

		if(IfBefore(Ae,ae,RulesO)==1) {
		    //System.out.println("HERE1");
		    FLAG=1;
		    if(Ae.Extensible()==1) {
			for(int j=0;j<nlink;j++) {
			    if(CheckResource(AE,PV,j)==1) {
				Ae.ChangeStart(j);
				PV.FixResource(Ae,j);
				flag=1;
				break;
			    }
			}
			if(flag==1) {
			   if(CheckResource(ae,PV,Ae.EndNode)==1) {
			       if(ae.Extensible()==1) {
				   ae.ChangeEnd(Ae.EndNode);
				   PV.FixResource(ae,i);
				   aes.removeElementAt(aes.size()-1);
				   aes.addElement(ae);
			       }

			       VOS.removeElementAt(i);
			       VOS.insertElementAt(aes,i);
			    } 
			}
		    }
		    AdapterEntityStack AES=new AdapterEntityStack();
		    AES.addElement(Ae);
		    VOS.insertElementAt(AES,i);
		    break;
		} if(IfEqual(Ae,ae,RulesO)==1) {
		    FLAG=1;
		    //System.out.println("HERE2");
		    if(ae.Extensible()==1) {
			if(CheckResource(ae,PV,i)==1) {
			    ae.ChangeEnd(AE.EndNode);
			    PV.FixResource(ae,i);
			    //I presume that it is enough to extend the adapter that 
			    //is already deployed on earlier stages;
			    VOS.removeElementAt(i);
			    VOS.insertElementAt(aes,i);
			}
		    } else {
			if(CheckResource(Ae,PV,i)==1) {
			    aes.addElement(Ae);
			    PV.FixResource(Ae,i);
			    //Is it enough to extend aes?
			    VOS.removeElementAt(i);
			    VOS.insertElementAt(aes,i);
			}
		    }
		} else {
		    //System.out.println("HERE3");
		    if(ae.Extensible()==1) {
			if(CheckResource(ae,PV,Ae.EndNode)==1) {
			    //ae.Print();AE.Print();
			    ae.ChangeEnd(AE.EndNode);
			    //ae.Print();
			    PV.FixResource(ae,i);
			    aes.removeElementAt(aes.size()-1);
			    aes.addElement(ae);
			    // I extend those adapters that can be extended 
			    // "ahead" on one hop
			    VOS.removeElementAt(i);
			    VOS.insertElementAt(aes,i);
			}
		    }
		}
	    }
	    //Some Adapter may be run after avery other adapter
	    // Then it needs to be added to the picture too unless
	    // it was done already before
	    if(FLAG==0) {//System.out.println("FLAG");
		int Start=0;
		int End=PV.size()-1;
		for(int i=0;i<VOS.size();i++) {
		    AdapterEntityStack aes=(AdapterEntityStack)VOS.elementAt(i);
		    for(int j=0;j<aes.size();j++) {
			AdaptationEntity ae=(AdaptationEntity)aes.elementAt(j);
			if(ae.StartNode<=AE.StartNode && ae.EndNode>=AE.EndNode) {
			    Start=ae.StartNode;
			    End=ae.EndNode;
			    //System.out.println("KKKKKKK "+Start+" "+End);
			} else {
			    if(AE.StartNode>=ae.EndNode) {
				//System.out.println("MMMM "+ae.EndNode+" "+Start);
				Start=Math.max(Start,ae.EndNode);
			    }
			    if(AE.EndNode<=ae.StartNode) { 
				End=Math.min(End,ae.StartNode);
				//System.out.println("LLLL "+ae.EndNode+" "+End);
			    }
			}
		    }
		}
		//		System.out.println("START END "+Start+" "+End);
		AdaptationEntity Ae=new AdaptationEntity(AE);
		if(AE.Extensible()==1) {
		
		    if(CheckResource(AE,PV,Start)==1 &&
		       CheckResource(AE,PV,End)==1) {
			Ae.ChangeStart(Start);
			Ae.ChangeEnd(End);
		    }
		}
		AdapterEntityStack AES=new AdapterEntityStack();
		AES.addElement(new AdaptationEntity(Ae));
		PV.FixResource(Ae,nlink);
		VOS.addElement(AES);       
	    }
	}
    }//EoF

    private void ResolveExtend(ProblemVector PV) {
	    for(int i=0;i<VOS.size();i++) {
		
		AdapterEntityStack aes=(AdapterEntityStack)VOS.elementAt(i);
		AdaptationEntity ae=(AdaptationEntity)aes.lastElement();
		AdaptationEntity Ae=new AdaptationEntity(ae);
		if(Ae.EndNode<PV.size()-1 && Ae.Extensible()==1) {
		    for(int j=PV.size()-1;j>Ae.EndNode;j--) {
			if(CheckResource(Ae,PV,j)==1) {
			    Ae.ChangeEnd(j);
			    PV.FixResource(Ae,j);
			    aes.removeElementAt(aes.size()-1);
			    aes.addElement(Ae);
			    VOS.removeElementAt(i);
			    VOS.insertElementAt(aes,i);
			    break;
			}
		    }
		}
	    }
    }//EoF


    public VectorAdaptationStack get() {
    	return VAS;
    }//EOF

    private int CheckResource(AdaptationEntity AE, ProblemVector PV, int i) {
	ResourceNode RD=AE.Adapter.AdapterDesires;
	ResourceNode RN=((ProblemVectorNode)PV.elementAt(i)).RestRNode;
	//RD.Print();
	//ProblemVectorNode PVN=(ProblemVectorNode)PV.elementAt(i);
	//PVN.Print();
	if(RD.CPUPower>RN.CPUPower||RD.Memory>RN.Memory||RD.HD>RN.HD) {
	    return 0;
	} else {
	    return 1;
	}
    }

    private int IfBefore(AdaptationEntity AE,
			 AdaptationEntity ae,
			 RulesOrder RulesO) {
	Adaptation A=AE.Adapter;
	Adaptation a=ae.Adapter;
	String key1=A.CalculateKey();
	String key2=a.CalculateKey();
	int k1=-1;
	int k2=-1;
	for(int i=0;i<RulesO.size();i++) {
	    String key=((Rule)RulesO.elementAt(i)).Key;
	    if(key.indexOf(key1)==0)k1=i;
	    if(key.indexOf(key2)==0)k2=i;
	}
	if(k1<0||k2<0) System.out.println("Keys are Unrecognized key1: "+
					  key1+" key2: "+key2);
	if(k1<k2) return 1;else return 0;
    }

    private int IfEqual(AdaptationEntity AE,
			AdaptationEntity ae,
			RulesOrder RulesO) {
	if(AE.Adapter.CalculateKey().indexOf(ae.Adapter.CalculateKey())==1)
	    return 1;
	else
	    return 0;
    }
    private VectorAdaptationStack ConvertEntityToAdapter(int NumberOfNodes) {
	String s=new String();
	for(int i=0;i<NumberOfNodes;i++) VAS.addElement(new AdaptationVector());
	for(int i=0;i<VOS.size();i++) {
	    AdapterEntityStack aes=(AdapterEntityStack)VOS.elementAt(i);
	    for(int j=0;j<aes.size();j++) {
		AdaptationEntity ae=(AdaptationEntity)aes.elementAt(j);
		AdaptationVector AV1=(AdaptationVector)VAS.elementAt(ae.StartNode);
		AdaptationVector AV2=(AdaptationVector)VAS.elementAt(ae.EndNode);
		//System.out.println("JJJJJJJJJJJ");ae.Print();
		//System.out.println("KKKKKKKKKKK");
		Adaptation A1=new Adaptation(ae.Adapter);
		if(A1.AdapterName.length()==0) {
		    s=new String(A1.Part(1));
		    A1.Name(s);
		}
		//System.out.println("LLLLL "+A1.AdapterName);A1.Print();
		AV1.addElement(A1);
		if(ae.Adapter.Unary>1) { 
		    Adaptation A2=new Adaptation(ae.Adapter);
		    if(ae.Adapter.AdapterName.indexOf(A2.Part(4))>-1) {
			s=new String(A2.Part(3));
		    } else {
			s=new String(A2.Part(2));
		    }
		    A2.Name(s);
		    AV2.insertElementAt(A2,0);
		}
		// Again, I beleive that it is enough to modify VOS
	    }
	}
	//System.out.println("NNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNNN");
	//VOS.Print();
	//System.out.println("OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO");
	//VAS.Print();
	return VAS;
    }
}//EoC
