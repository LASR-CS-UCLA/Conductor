package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class  SetOfAdaptations {

    private final int LR=0;
    private final int RL=1;

    public VectorOfStacks VectorOfStacksLR;
    public VectorOfStacks VectorOfStacksRL;
    // VectorStacks contains stacks of AdaptationEntity's
    // Stack is also vector

    public SetOfAdaptations(ProblemVector PV,
			    AdapterDB ADB) {

	// Process ProblemVector PV
	int Size=PV.size();
	    VectorOfStacksLR=new VectorOfStacks();
	    VectorOfStacksRL=new VectorOfStacks();

	for(int i=0;i<Size;i++) {
	    // Stacks that keep Adaptations for this Link&Node
	    AdapterEntityStack AESLR=new AdapterEntityStack();
	    AdapterEntityStack AESRL=new AdapterEntityStack();

	    // Convert link&node description into Problem
	    ProblemVectorNode PVN=(ProblemVectorNode)PV.elementAt(i);
	    
	    AdaptationVector Adapters=LinkNodeDescriptionToProblem(PVN,
								   ADB);
	    
	    int Size1=Adapters.size();
	    for(int j=0;j<Size1;j++) {
		// Put adapter into AdapterEntity's(one for LR, one for RL)
		Adaptation A=(Adaptation)Adapters.elementAt(j);
		AdaptationEntity AELR=new AdaptationEntity(A,
							   PVN.NodeIDN,
							   i,
							   PVN.NextNeighbor,
							   i+1,
							   LR,
							   Size);
		AdaptationEntity AERL=new AdaptationEntity(new Adaptation(A),
							   PVN.NodeIDN,
							   i,
							   PVN.NextNeighbor,
							   i+1,
							   RL,
							   Size);
		AELR.Instruction(LR);
		AERL.Instruction(RL);
		//System.out.println("LLLLLLLLLLLLLLLLLLL");
		//AELR.Print();
		//AERL.Print();
		//System.out.println("KKKKKKKKKKKKKKKKKKK");
		// Put AdapterEntities into Stacks
		AESLR.addElement(AELR);
		//System.out.println("KKKKKKKKKKKKKKKKKKK");
		AESRL.addElement(AERL);
		//System.out.println("KKKKKKKKKKKKKKKKKKK");
	    }
	    // Put Stacks into VectorStacks
	    VectorOfStacksLR.addElement(AESLR);
	    VectorOfStacksRL.insertElementAt(AESRL,0);
	}
	//System.out.println("VECTORS OF ADAPTER STACKSRL");
	//VectorOfStacksRL.Print();
	//System.out.println("VECTORS OF ADAPTER STACKSLR");
	//VectorOfStacksLR.Print();
    }

    private AdaptationVector 
	LinkNodeDescriptionToProblem(
				     ProblemVectorNode PVN,
				     AdapterDB ADB){
	AdaptationVector A=new AdaptationVector();
	AdaptationVector AA=new AdaptationVector();

	Compress COMPRESS=new Compress();
	Encrypt ENCRYPT=new Encrypt();
	Schedule SCHEDULE=new Schedule();

	if((AA=COMPRESS.evaluate(PVN,ADB))!=null) {
	    for(int i=0;i<AA.size();i++)A.addElement(AA.elementAt(i));
	}
	if((AA=ENCRYPT.evaluate(PVN,ADB))!=null) {
	    for(int i=0;i<AA.size();i++)A.addElement(AA.elementAt(i));
	}
	if((AA=SCHEDULE.evaluate(PVN,ADB))!=null) {
	    for(int i=0;i<AA.size();i++)A.addElement(AA.elementAt(i));
	}

	return A;
    }
    public VectorOfStacks AdapterVectorLR() {
	return VectorOfStacksLR;
    }

    public VectorOfStacks AdapterVectorRL() {
	return VectorOfStacksRL;
    }
}
