
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;


public class ErrorTag extends SpecificTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        extraInfo_visited = false;
        type_visited = false;
        isEnd_visited = false;
        isError_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public ErrorTag clone() throws CloneNotSupportedException {
        ErrorTag node = (ErrorTag)super.clone();
        node.extraInfo_visited = false;
        node.type_visited = false;
        node.isEnd_visited = false;
        node.isError_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ErrorTag copy() {
      try {
          ErrorTag node = (ErrorTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ErrorTag fullCopy() {
        ErrorTag res = (ErrorTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 8

    public ErrorTag() {
        super();


    }

    // Declared in NBT.ast at line 10


    // Declared in NBT.ast line 8
    public ErrorTag(String p0) {
        setError(p0);
    }

    // Declared in NBT.ast at line 14


  protected int numChildren() {
    return 0;
  }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 8
    public void setError(String value) {
        tokenString_Error = value;
    }

    // Declared in NBT.ast at line 5

    protected String tokenString_Error;

    // Declared in NBT.ast at line 6

    public String getError() {
        return tokenString_Error != null ? tokenString_Error : "";
    }

    protected boolean extraInfo_visited = false;
    // Declared in DumpTree.jrag at line 25
 @SuppressWarnings({"unchecked", "cast"})     public String extraInfo() {
        if(extraInfo_visited)
            throw new RuntimeException("Circular definition of attr: extraInfo in class: ");
        extraInfo_visited = true;
        String extraInfo_value = extraInfo_compute();
        extraInfo_visited = false;
        return extraInfo_value;
    }

    private String extraInfo_compute() {  return ": \""+getError()+'"';  }

    protected boolean type_visited = false;
    // Declared in DumpTree.jrag at line 43
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "Error tag";  }

    protected boolean isEnd_visited = false;
    // Declared in NBT.jrag at line 5
 @SuppressWarnings({"unchecked", "cast"})     public boolean isEnd() {
        if(isEnd_visited)
            throw new RuntimeException("Circular definition of attr: isEnd in class: ");
        isEnd_visited = true;
        boolean isEnd_value = isEnd_compute();
        isEnd_visited = false;
        return isEnd_value;
    }

    private boolean isEnd_compute() {  return true;  }

    protected boolean isError_visited = false;
    // Declared in NBT.jrag at line 9
 @SuppressWarnings({"unchecked", "cast"})     public boolean isError() {
        if(isError_visited)
            throw new RuntimeException("Circular definition of attr: isError in class: ");
        isError_visited = true;
        boolean isError_value = isError_compute();
        isError_visited = false;
        return isError_value;
    }

    private boolean isError_compute() {  return true;  }

}
