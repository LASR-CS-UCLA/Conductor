package FMG.Conductor.sosp;

class AdaptationEntity {

    Adaptation Adapter;
    String StartAddress;
    int StartNode;
    String EndAddress;
    int EndNode;

    public AdaptationEntity(AdaptationEntity AE) {
	Adapter=new Adaptation(AE.Adapter);
	StartAddress=new String(AE.StartAddress);
	StartNode=AE.StartNode;
	EndAddress=new String(AE.EndAddress);
	EndNode=AE.EndNode;  
    }

    public AdaptationEntity(Adaptation A,
			    String NodeIDN,
			    int NodeNumber,
			    String NextNodeID,
			    int NextNodeNumber,
			    int direction,
			    int NumberOfNodes) {
	//Adapter=new Adaptation();
	Adapter=A;
	if(direction==0) {
	    StartAddress=new String(NodeIDN);
	    StartNode=NodeNumber;
	    EndAddress=new String(NextNodeID);
	    EndNode=NextNodeNumber;
	} else {
	    StartAddress=new String(NextNodeID);
	    StartNode=NumberOfNodes-NextNodeNumber-1;
	    EndAddress=new String(NodeIDN);
	    EndNode=NumberOfNodes-NodeNumber-1;
	}
    }
    public int Extensible() {
	return Adapter.extensible();
    }

    public void ChangeEnd(int i) {
	EndNode=i;
    }

    public void ChangeStart(int i) {
	StartNode=i;
    }

    public void Print() {
	System.out.println("ADAPTATION ENTITY************************************");
	Adapter.Print();
	System.out.println("StartAddress "+StartAddress);
	System.out.println("StartNode "+StartNode);
	System.out.println("EndAddress "+EndAddress);
	System.out.println("EndNode "+EndNode);
    }
    public void Instruction(int i) {
	if(((String)Adapter.Problem).indexOf("SCHEDULE")==0) {
	    if(((String)Adapter.Instruction).indexOf("Left")==0 && i==1) {
		//Left node is wireless ;) i=1 means data here goes right to left
		// then trigger is here
		String s=Adapter.AdapterID;
		if(s.indexOf(".")>-1) {
		    s=s.substring(0,s.lastIndexOf("."))+"Trigger_"+
			s.substring(s.lastIndexOf("."),s.length());
		} else {
		    s="Trigger_"+s;
		}
		Adapter.Name(s);
		//Adapter.Unary(1);
		//EndNode=StartNode;
	    }
	}
    }
}
