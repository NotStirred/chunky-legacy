
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;


public class CompoundTag extends SpecificTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        toString_visited = false;
        type_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public CompoundTag clone() throws CloneNotSupportedException {
        CompoundTag node = (CompoundTag)super.clone();
        node.toString_visited = false;
        node.type_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public CompoundTag copy() {
      try {
          CompoundTag node = (CompoundTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public CompoundTag fullCopy() {
        CompoundTag res = (CompoundTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.jadd at line 146


	public static SpecificTag read(DataInputStream in) {
		CompoundTag tagThis = new CompoundTag(new List<AnyTag>());
		while (true) {
			AnyTag last = NamedTag.read(in);
			tagThis.addItem(last);
			if (last.isEnd())
				break;
		}
		return tagThis;
	}

    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 19

    public CompoundTag() {
        super();

        setChild(new List(), 0);

    }

    // Declared in NBT.ast at line 11


    // Declared in NBT.ast line 19
    public CompoundTag(List<AnyTag> p0) {
        setChild(p0, 0);
    }

    // Declared in NBT.ast at line 15


  protected int numChildren() {
    return 1;
  }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 19
    public void setItemList(List<AnyTag> list) {
        setChild(list, 0);
    }

    // Declared in NBT.ast at line 6


    public int getNumItem() {
        return getItemList().getNumChild();
    }

    // Declared in NBT.ast at line 10


     @SuppressWarnings({"unchecked", "cast"})  public AnyTag getItem(int i) {
        return (AnyTag)getItemList().getChild(i);
    }

    // Declared in NBT.ast at line 14


    public void addItem(AnyTag node) {
        List<AnyTag> list = (parent == null || state == null) ? getItemListNoTransform() : getItemList();
        list.addChild(node);
    }

    // Declared in NBT.ast at line 19


    public void addItemNoTransform(AnyTag node) {
        List<AnyTag> list = getItemListNoTransform();
        list.addChild(node);
    }

    // Declared in NBT.ast at line 24


    public void setItem(AnyTag node, int i) {
        List<AnyTag> list = getItemList();
        list.setChild(node, i);
    }

    // Declared in NBT.ast at line 28

    public List<AnyTag> getItems() {
        return getItemList();
    }

    // Declared in NBT.ast at line 31

    public List<AnyTag> getItemsNoTransform() {
        return getItemListNoTransform();
    }

    // Declared in NBT.ast at line 35


     @SuppressWarnings({"unchecked", "cast"})  public List<AnyTag> getItemList() {
        List<AnyTag> list = (List<AnyTag>)getChild(0);
        list.getNumChild();
        return list;
    }

    // Declared in NBT.ast at line 41


     @SuppressWarnings({"unchecked", "cast"})  public List<AnyTag> getItemListNoTransform() {
        return (List<AnyTag>)getChildNoTransform(0);
    }

    protected boolean toString_visited = false;
    // Declared in DumpTree.jrag at line 38
 @SuppressWarnings({"unchecked", "cast"})     public String toString() {
        if(toString_visited)
            throw new RuntimeException("Circular definition of attr: toString in class: ");
        toString_visited = true;
        String toString_value = toString_compute();
        toString_visited = false;
        return toString_value;
    }

    private String toString_compute() {  return type()+":\n"+dumpTree();  }

    protected boolean type_visited = false;
    // Declared in DumpTree.jrag at line 56
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "TAG_Compound";  }

}
