
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;

public class Tag extends ASTNode<ASTNode> implements Cloneable {
    public void flushCache() {
        super.flushCache();
        isError_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public Tag clone() throws CloneNotSupportedException {
        Tag node = (Tag)super.clone();
        node.isError_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public Tag copy() {
      try {
          Tag node = (Tag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public Tag fullCopy() {
        Tag res = (Tag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 1

    public Tag() {
        super();


    }

    // Declared in NBT.ast at line 9


  protected int numChildren() {
    return 0;
  }

    protected boolean isError_visited = false;
    // Declared in NBT.jrag at line 8
 @SuppressWarnings({"unchecked", "cast"})     public boolean isError() {
        if(isError_visited)
            throw new RuntimeException("Circular definition of attr: isError in class: ");
        isError_visited = true;
        boolean isError_value = isError_compute();
        isError_visited = false;
        return isError_value;
    }

    private boolean isError_compute() {  return false;  }

}
