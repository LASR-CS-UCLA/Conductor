package FMG.Conductor.planning;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PlanningInfo {
  
  public NodeID node = new NodeID();
  
  public PlanningInfo(NodeID addr) {
    node.copy(addr);
  }

  public PlanningInfo(PlanningInfo pi) {
    node.copy(pi.node);
  }
  
  public PlanningInfo(DataInputStream is) throws IOException {
    node.readSelf(is);
  }

  public PlanningInfo( byte[] obj ) {
    ByteArrayInputStream bais = new ByteArrayInputStream(obj);
    try {
      DataInputStream dis = new DataInputStream(bais);
      node = new NodeID();
      readSelf(dis);
    } catch (IOException e) {
      System.err.println("PlanningInfo(byte[]) " +  "[" + e + "]");
      System.exit(1);
    }
  }
  
  public void readSelf(DataInputStream is) throws IOException {
    node.readSelf(is);
  }
  
  public void writeSelf(DataOutputStream os) throws IOException {
    node.writeSelf(os);
  }
  
  public String toString() {
    return "PlanningInfo(" + node + ")";
  }

  public byte[] serialize() {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    
    try {
      DataOutputStream dos = new DataOutputStream(baos);
      
      writeSelf(dos);
      dos.flush();
      dos.close();
    } catch (IOException e) {
      System.err.println("PlanningInfo: Error serializing itself " + 
			 "[" + e + "]");
      System.exit(1);
    }
    
    return baos.toByteArray();
    
  }
}
