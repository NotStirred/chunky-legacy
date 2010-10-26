
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;



public class NamedTag extends AnyTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        type_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public NamedTag clone() throws CloneNotSupportedException {
        NamedTag node = (NamedTag)super.clone();
        node.type_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public NamedTag copy() {
      try {
          NamedTag node = (NamedTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public NamedTag fullCopy() {
        NamedTag res = (NamedTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.jadd at line 6


	public static AnyTag read(DataInputStream in) {
		try {
			byte type = in.readByte();
			if (type == 0) {
				return new EndTag();
			} else {
				SpecificTag name = StringTag.read(in);
				SpecificTag payload = SpecificTag.read(type, in);
				return new NamedTag(name, payload);
			}
		} catch (IOException e) {
			return new ErrorTag("IOException while reading named tag:\n"+
					e.getMessage());
		}
	}

    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 5

    public NamedTag() {
        super();


    }

    // Declared in NBT.ast at line 10


    // Declared in NBT.ast line 5
    public NamedTag(SpecificTag p0, SpecificTag p1) {
        setChild(p0, 0);
        setChild(p1, 1);
    }

    // Declared in NBT.ast at line 15


  protected int numChildren() {
    return 2;
  }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 5
    public void setName(SpecificTag node) {
        setChild(node, 0);
    }

    // Declared in NBT.ast at line 5

    public SpecificTag getName() {
        return (SpecificTag)getChild(0);
    }

    // Declared in NBT.ast at line 9


    public SpecificTag getNameNoTransform() {
        return (SpecificTag)getChildNoTransform(0);
    }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 5
    public void setTag(SpecificTag node) {
        setChild(node, 1);
    }

    // Declared in NBT.ast at line 5

    public SpecificTag getTag() {
        return (SpecificTag)getChild(1);
    }

    // Declared in NBT.ast at line 9


    public SpecificTag getTagNoTransform() {
        return (SpecificTag)getChildNoTransform(1);
    }

    protected boolean type_visited = false;
    // Declared in DumpTree.jrag at line 44
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "Named Tag";  }

}
