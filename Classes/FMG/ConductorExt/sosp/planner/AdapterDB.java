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

class AdapterDB {

    public Hashtable DBF;
    public Hashtable AdapterFunctionTable;
    public AdaptationVector AV;
    public Adaptation A;
    private String key;
    private Integer c;
    private DataInputStream inFile;

    public AdapterDB() {
	DBF=new Hashtable();
    }

    public AdapterDB (String File) {
	DBF=new Hashtable();
	AdapterDBRead(File);
    }

    public void AdapterDBPut(Adaptation A) {
	AV=null;
	AdapterFunctionTable=null;
	if(DBF.contains(A.Problem)) {
	    //Extract AdaptationFunctionTable
	    AdapterFunctionTable=(Hashtable)DBF.get(A.Problem);
	    //Extract AdaptationVector
	    key=A.CalculateKey();
	    if(AdapterFunctionTable.contains(key))
		AV=(AdaptationVector)AdapterFunctionTable.get(key);
	}
	// Put new Adapter to new AdapterVector
	if(AV==null)
	    AV=new AdaptationVector();
	if(AdapterFunctionTable==null)
	    AdapterFunctionTable= new Hashtable();
	AV.addElement(A);
	// Put Vector to new AdapterFunctionTable
	// with all important functionality
	key=A.CalculateKey();
	AdapterFunctionTable.put(key,AV);

	// Put this table to DBF
	DBF.put(A.Problem,AdapterFunctionTable);
    }

    public void AdapterDBRead(String File) {
	try {
	    DataInputStream inFile;
	    inFile = new DataInputStream(
		     new BufferedInputStream(
		     new FileInputStream(File)));
	    for(;;) {
		Adaptation A=new Adaptation();
		A.AdaptationRead(inFile);
		if(A.Problem.compareTo("EOF")==0)break;
		AdapterDBPut(A);
	    }
	} catch (IOException e) { 
	    System.out.println("IO is suffered ");
	}
    }

    public void Print() {
	Enumeration e=DBF.keys();
	while(e.hasMoreElements()) {
	    String s = (String) e.nextElement();
	    
	    AdapterFunctionTable=(Hashtable)DBF.get(s);
	    Enumeration e1=AdapterFunctionTable.keys();
	    while(e1.hasMoreElements()) {
		String s1 = (String) e1.nextElement();
		System.out.println("Function: "+s1);
		AdaptationVector AV=
		    (AdaptationVector)AdapterFunctionTable.get(s1);
		AV.Print();
	    }
	}
    }
}
