
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;


public class ListTag extends SpecificTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
        toString_visited = false;
        type_visited = false;
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public ListTag clone() throws CloneNotSupportedException {
        ListTag node = (ListTag)super.clone();
        node.toString_visited = false;
        node.type_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ListTag copy() {
      try {
          ListTag node = (ListTag)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ListTag fullCopy() {
        ListTag res = (ListTag)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in NBT.jadd at line 128


	public static SpecificTag read(DataInputStream in) {
		try {
			byte itemType = in.readByte();
			if (itemType == 0)
				return new ErrorTag("Cannot create list of TAG_End");
			int nitems = in.readInt();
			ListTag tagThis = new ListTag(itemType, new List<SpecificTag>());
			for (int i = 0; i < nitems; ++i) {
				SpecificTag last = SpecificTag.read(itemType, in);
				tagThis.addItem(last);
			}
			return tagThis;
		} catch (IOException e) {
			return new ErrorTag("IOException while reading TAG_List:\n"+
					e.getMessage());
		}
	}

    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 18

    public ListTag() {
        super();

        setChild(new List(), 0);

    }

    // Declared in NBT.ast at line 11


    // Declared in NBT.ast line 18
    public ListTag(byte p0, List<SpecificTag> p1) {
        setType(p0);
        setChild(p1, 0);
    }

    // Declared in NBT.ast at line 16


  protected int numChildren() {
    return 1;
  }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 18
    public void setType(byte value) {
        tokenbyte_Type = value;
    }

    // Declared in NBT.ast at line 5

    protected byte tokenbyte_Type;

    // Declared in NBT.ast at line 6

    public byte getType() {
        return tokenbyte_Type;
    }

    // Declared in NBT.ast at line 2
    // Declared in NBT.ast line 18
    public void setItemList(List<SpecificTag> list) {
        setChild(list, 0);
    }

    // Declared in NBT.ast at line 6


    public int getNumItem() {
        return getItemList().getNumChild();
    }

    // Declared in NBT.ast at line 10


     @SuppressWarnings({"unchecked", "cast"})  public SpecificTag getItem(int i) {
        return (SpecificTag)getItemList().getChild(i);
    }

    // Declared in NBT.ast at line 14


    public void addItem(SpecificTag node) {
        List<SpecificTag> list = (parent == null || state == null) ? getItemListNoTransform() : getItemList();
        list.addChild(node);
    }

    // Declared in NBT.ast at line 19


    public void addItemNoTransform(SpecificTag node) {
        List<SpecificTag> list = getItemListNoTransform();
        list.addChild(node);
    }

    // Declared in NBT.ast at line 24


    public void setItem(SpecificTag node, int i) {
        List<SpecificTag> list = getItemList();
        list.setChild(node, i);
    }

    // Declared in NBT.ast at line 28

    public List<SpecificTag> getItems() {
        return getItemList();
    }

    // Declared in NBT.ast at line 31

    public List<SpecificTag> getItemsNoTransform() {
        return getItemListNoTransform();
    }

    // Declared in NBT.ast at line 35


     @SuppressWarnings({"unchecked", "cast"})  public List<SpecificTag> getItemList() {
        List<SpecificTag> list = (List<SpecificTag>)getChild(0);
        list.getNumChild();
        return list;
    }

    // Declared in NBT.ast at line 41


     @SuppressWarnings({"unchecked", "cast"})  public List<SpecificTag> getItemListNoTransform() {
        return (List<SpecificTag>)getChildNoTransform(0);
    }

    protected boolean toString_visited = false;
    // Declared in DumpTree.jrag at line 39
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
    // Declared in DumpTree.jrag at line 55
 @SuppressWarnings({"unchecked", "cast"})     public String type() {
        if(type_visited)
            throw new RuntimeException("Circular definition of attr: type in class: ");
        type_visited = true;
        String type_value = type_compute();
        type_visited = false;
        return type_value;
    }

    private String type_compute() {  return "TAG_List";  }

}
