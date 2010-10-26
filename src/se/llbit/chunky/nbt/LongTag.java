
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;


public class LongTag extends SpecificTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        extraInfo_visited = false;
        type_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public LongTag clone() throws CloneNotSupportedException {
        LongTag node = (LongTag)super.clone();
        node.extraInfo_visited = false;
        node.type_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public LongTag copy() {
      try {
          LongTag node = (LongTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public LongTag fullCopy() {
        LongTag res = (LongTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.jadd at line 76


	public static SpecificTag read(DataInputStream in) {
		try {
			return new LongTag(in.readLong());
		} catch (IOException e) {
			return new ErrorTag("IOException while reading TAG_Long:\n"+
					e.getMessage());
		}
	}

    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 13

    public LongTag() {
        super();


    }

    // Declared in NBT.ast at line 10


    // Declared in NBT.ast line 13
    public LongTag(long p0) {
        setData(p0);
    }

    // Declared in NBT.ast at line 14


  protected int numChildren() {
    return 0;
  }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 13
    public void setData(long value) {
        tokenlong_Data = value;
    }

    // Declared in NBT.ast at line 5

    protected long tokenlong_Data;

    // Declared in NBT.ast at line 6

    public long getData() {
        return tokenlong_Data;
    }

    protected boolean extraInfo_visited = false;
    // Declared in DumpTree.jrag at line 29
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
    // Declared in DumpTree.jrag at line 50
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "TAG_Long";  }

}
