
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;


public class EndTag extends SpecificTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        type_visited = false;
        isEnd_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public EndTag clone() throws CloneNotSupportedException {
        EndTag node = (EndTag)super.clone();
        node.type_visited = false;
        node.isEnd_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public EndTag copy() {
      try {
          EndTag node = (EndTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public EndTag fullCopy() {
        EndTag res = (EndTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 9

    public EndTag() {
        super();


    }

    // Declared in NBT.ast at line 9


  protected int numChildren() {
    return 0;
  }

    protected boolean type_visited = false;
    // Declared in DumpTree.jrag at line 46
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "TAG_End";  }

    protected boolean isEnd_visited = false;
    // Declared in NBT.jrag at line 6
 @SuppressWarnings({"unchecked", "cast"})     public boolean isEnd() {
        if(isEnd_visited)
            throw new RuntimeException("Circular definition of attr: isEnd in class: ");
        isEnd_visited = true;
        boolean isEnd_value = isEnd_compute();
        isEnd_visited = false;
        return isEnd_value;
    }

    private boolean isEnd_compute() {  return true;  }

}
