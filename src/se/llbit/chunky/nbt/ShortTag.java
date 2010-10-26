
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;


public class ShortTag extends SpecificTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        extraInfo_visited = false;
        type_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public ShortTag clone() throws CloneNotSupportedException {
        ShortTag node = (ShortTag)super.clone();
        node.extraInfo_visited = false;
        node.type_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ShortTag copy() {
      try {
          ShortTag node = (ShortTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ShortTag fullCopy() {
        ShortTag res = (ShortTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.jadd at line 58


	public static SpecificTag read(DataInputStream in) {
		try {
			return new ShortTag(in.readShort());
		} catch (IOException e) {
			return new ErrorTag("IOException while reading TAG_Short:\n"+
					e.getMessage());
		}
	}

    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 11

    public ShortTag() {
        super();


    }

    // Declared in NBT.ast at line 10


    // Declared in NBT.ast line 11
    public ShortTag(short p0) {
        setData(p0);
    }

    // Declared in NBT.ast at line 14


  protected int numChildren() {
    return 0;
  }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 11
    public void setData(short value) {
        tokenshort_Data = value;
    }

    // Declared in NBT.ast at line 5

    protected short tokenshort_Data;

    // Declared in NBT.ast at line 6

    public short getData() {
        return tokenshort_Data;
    }

    protected boolean extraInfo_visited = false;
    // Declared in DumpTree.jrag at line 27
 @SuppressWarnings({"unchecked", "cast"})     public String extraInfo() {
        if(extraInfo_visited)
            throw new RuntimeException("Circular definition of attr: extraInfo in class: ");
        extraInfo_visited = true;
        String extraInfo_value = extraInfo_compute();
        extraInfo_visited = false;
        return extraInfo_value;
    }

    private String extraInfo_compute() {  return ": "+getData();  }

    protected boolean type_visited = false;
    // Declared in DumpTree.jrag at line 48
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "TAG_Short";  }

}
