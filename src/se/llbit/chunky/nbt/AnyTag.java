
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;



public abstract class AnyTag extends Tag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        toString_visited = false;
        isEnd_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public AnyTag clone() throws CloneNotSupportedException {
        AnyTag node = (AnyTag)super.clone();
        node.toString_visited = false;
        node.isEnd_visited = false;
        return node;
    }
    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 3

    public AnyTag() {
        super();


    }

    // Declared in NBT.ast at line 9


  protected int numChildren() {
    return 0;
  }

    // Declared in DumpTree.jrag at line 41
 @SuppressWarnings({"unchecked", "cast"})     public abstract String type();
    protected boolean toString_visited = false;
    // Declared in DumpTree.jrag at line 37
 @SuppressWarnings({"unchecked", "cast"})     public String toString() {
        if(toString_visited)
            throw new RuntimeException("Circular definition of attr: toString in class: ");
        toString_visited = true;
        String toString_value = toString_compute();
        toString_visited = false;
        return toString_value;
    }

    private String toString_compute() {  return type()+extraInfo();  }

    protected boolean isEnd_visited = false;
    // Declared in NBT.jrag at line 4
 @SuppressWarnings({"unchecked", "cast"})     public boolean isEnd() {
        if(isEnd_visited)
            throw new RuntimeException("Circular definition of attr: isEnd in class: ");
        isEnd_visited = true;
        boolean isEnd_value = isEnd_compute();
        isEnd_visited = false;
        return isEnd_value;
    }

    private boolean isEnd_compute() {  return false;  }

}
