package FMG.Conductor.extensions.sosp.planner;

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
