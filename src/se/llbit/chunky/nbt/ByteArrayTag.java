
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;


public class ByteArrayTag extends SpecificTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        type_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public ByteArrayTag clone() throws CloneNotSupportedException {
        ByteArrayTag node = (ByteArrayTag)super.clone();
        node.type_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ByteArrayTag copy() {
      try {
          ByteArrayTag node = (ByteArrayTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ByteArrayTag fullCopy() {
        ByteArrayTag res = (ByteArrayTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.jadd at line 103


	public static SpecificTag read(DataInputStream in) {
		try {
			int length = in.readInt();
			byte[] data = new byte[length];
			in.readFully(data, 0, length);
			return new ByteArrayTag(data);
		} catch (IOException e) {
			return new ErrorTag("IOException while reading TAG_Byte_Array:\n"+
					e.getMessage());
		}
	}

    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 16

    public ByteArrayTag() {
        super();


    }

    // Declared in NBT.ast at line 10


    // Declared in NBT.ast line 16
    public ByteArrayTag(byte[] p0) {
        setData(p0);
    }

    // Declared in NBT.ast at line 14


  protected int numChildren() {
    return 0;
  }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 16
    public void setData(byte[] value) {
        tokenbyte_a_Data = value;
    }

    // Declared in NBT.ast at line 5

    protected byte[] tokenbyte_a_Data;

    // Declared in NBT.ast at line 6

    public byte[] getData() {
        return tokenbyte_a_Data;
    }

    protected boolean type_visited = false;
    // Declared in DumpTree.jrag at line 53
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "TAG_Byte_Array";  }

}
