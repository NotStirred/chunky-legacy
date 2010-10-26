
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;

// Generated with JastAdd II (http://jastadd.org) version R20100416

public class ASTNode<T extends ASTNode> implements Cloneable, Iterable<T> {
    public void flushCache() {
        dumpTree_visited = false;
        dumpTree_StringBuffer_visited = null;
        dumpTree_StringBuffer_String_visited = null;
        extraInfo_visited = false;
    }
    public void flushCollectionCache() {
    }
     @SuppressWarnings({"unchecked", "cast"})  public ASTNode<T> clone() throws CloneNotSupportedException {
        ASTNode node = (ASTNode)super.clone();
        node.dumpTree_visited = false;
        node.dumpTree_StringBuffer_visited = null;
        node.dumpTree_StringBuffer_String_visited = null;
        node.extraInfo_visited = false;
        return node;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ASTNode<T> copy() {
      try {
          ASTNode node = (ASTNode)clone();
          if(children != null) node.children = (ASTNode[])children.clone();
          return node;
      } catch (CloneNotSupportedException e) {
      }
      System.err.println("Error: Could not clone node of type " + getClass().getName() + "!");
      return null;
    }
     @SuppressWarnings({"unchecked", "cast"})  public ASTNode<T> fullCopy() {
        ASTNode res = (ASTNode)copy();
        for(int i = 0; i < getNumChildNoTransform(); i++) {
          ASTNode node = getChildNoTransform(i);
          if(node != null) node = node.fullCopy();
          res.setChild(node, i);
        }
        return res;
    }
    // Declared in ASTNode.ast at line 3
    // Declared in ASTNode.ast line 0

    public ASTNode() {
        super();


    }

    // Declared in ASTNode.ast at line 9


   public static final boolean generatedWithCircularEnabled = true;

    // Declared in ASTNode.ast at line 10

   public static final boolean generatedWithCacheCycle = true;

    // Declared in ASTNode.ast at line 11

   public static final boolean generatedWithComponentCheck = false;

    // Declared in ASTNode.ast at line 12

   protected static ASTNode$State state = new ASTNode$State();

    // Declared in ASTNode.ast at line 13

   public final ASTNode$State state() { return state; }

    // Declared in ASTNode.ast at line 14

  @SuppressWarnings("cast") public T getChild(int i) {
    return (T)getChildNoTransform(i);
  }

    // Declared in ASTNode.ast at line 17

  private int childIndex;

    // Declared in ASTNode.ast at line 18

  public int getIndexOfChild(ASTNode node) {
    if(node != null && node.childIndex < getNumChildNoTransform() && node == getChildNoTransform(node.childIndex))
      return node.childIndex;
    for(int i = 0; i < getNumChildNoTransform(); i++)
      if(getChildNoTransform(i) == node) {
        node.childIndex = i;
        return i;
      }
    return -1;
  }

    // Declared in ASTNode.ast at line 29


  public void addChild(T node) {
    setChild(node, getNumChildNoTransform());
  }

    // Declared in ASTNode.ast at line 32

  @SuppressWarnings("cast") public final T getChildNoTransform(int i) {
    return (T)children[i];
  }

    // Declared in ASTNode.ast at line 35

  protected int numChildren;

    // Declared in ASTNode.ast at line 36

  protected int numChildren() {
    return numChildren;
  }

    // Declared in ASTNode.ast at line 39

  public int getNumChild() {
    return numChildren();
  }

    // Declared in ASTNode.ast at line 42

  public final int getNumChildNoTransform() {
    return numChildren();
  }

    // Declared in ASTNode.ast at line 45

  public void setChild(T node, int i) {
    if(children == null) {
      children = new ASTNode[i + 1];
    } else if (i >= children.length) {
      ASTNode c[] = new ASTNode[i << 1];
      System.arraycopy(children, 0, c, 0, children.length);
      children = c;
    }
    children[i] = node;
    if(i >= numChildren) numChildren = i+1;
    if(node != null) { node.setParent(this); node.childIndex = i; }
  }

    // Declared in ASTNode.ast at line 57

  public void insertChild(T node, int i) {
    if(children == null) {
      children = new ASTNode[i + 1];
      children[i] = node;
    } else {
      ASTNode c[] = new ASTNode[children.length + 1];
      System.arraycopy(children, 0, c, 0, i);
      c[i] = node;
      if(i < children.length)
        System.arraycopy(children, i, c, i+1, children.length-i);
      children = c;
    }
    numChildren++;
    if(node != null) { node.setParent(this); node.childIndex = i; }
  }

    // Declared in ASTNode.ast at line 72

  public void removeChild(int i) {
    if(children != null) {
      ASTNode child = (ASTNode)children[i];
      if(child != null) {
        child.setParent(null);
        child.childIndex = -1;
      }
      System.arraycopy(children, i+1, children, i, children.length-i-1);
      numChildren--;
    }
  }

    // Declared in ASTNode.ast at line 83

  public ASTNode getParent() {
    return (ASTNode)parent;
  }

    // Declared in ASTNode.ast at line 86

  public void setParent(ASTNode node) {
    parent = node;
  }

    // Declared in ASTNode.ast at line 89

  protected ASTNode parent;

    // Declared in ASTNode.ast at line 90

  protected ASTNode[] children;

    // Declared in ASTNode.ast at line 97

    public java.util.Iterator<T> iterator() {
        return new java.util.Iterator<T>() {
            private int counter = 0;
            public boolean hasNext() {
                return counter < getNumChild();
            }
            @SuppressWarnings("unchecked") public T next() {
                if(hasNext())
                    return (T)getChild(counter++);
                else
                    return null;
            }
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    protected boolean dumpTree_visited = false;
    // Declared in DumpTree.jrag at line 3
 @SuppressWarnings({"unchecked", "cast"})     public String dumpTree() {
        if(dumpTree_visited)
            throw new RuntimeException("Circular definition of attr: dumpTree in class: ");
        dumpTree_visited = true;
        String dumpTree_value = dumpTree_compute();
        dumpTree_visited = false;
        return dumpTree_value;
    }

    private String dumpTree_compute() {
		StringBuffer buff = new StringBuffer(4096);
		buff = dumpTree(buff, "");
		return buff.toString();
	}

    protected java.util.Set dumpTree_StringBuffer_visited;
    // Declared in DumpTree.jrag at line 9
 @SuppressWarnings({"unchecked", "cast"})     public StringBuffer dumpTree(StringBuffer buff) {
        Object _parameters = buff;
if(dumpTree_StringBuffer_visited == null) dumpTree_StringBuffer_visited = new java.util.HashSet(4);
        if(dumpTree_StringBuffer_visited.contains(_parameters))
            throw new RuntimeException("Circular definition of attr: dumpTree in class: ");
        dumpTree_StringBuffer_visited.add(_parameters);
        StringBuffer dumpTree_StringBuffer_value = dumpTree_compute(buff);
        dumpTree_StringBuffer_visited.remove(_parameters);
        return dumpTree_StringBuffer_value;
    }

    private StringBuffer dumpTree_compute(StringBuffer buff) {
		buff.append(getClass().getName() + extraInfo());
		buff.append('\n');
		return buff;
	}

    protected java.util.Set dumpTree_StringBuffer_String_visited;
    // Declared in DumpTree.jrag at line 15
 @SuppressWarnings({"unchecked", "cast"})     public StringBuffer dumpTree(StringBuffer buff, String indent) {
        java.util.List _parameters = new java.util.ArrayList(2);
        _parameters.add(buff);
        _parameters.add(indent);
if(dumpTree_StringBuffer_String_visited == null) dumpTree_StringBuffer_String_visited = new java.util.HashSet(4);
        if(dumpTree_StringBuffer_String_visited.contains(_parameters))
            throw new RuntimeException("Circular definition of attr: dumpTree in class: ");
        dumpTree_StringBuffer_String_visited.add(_parameters);
        StringBuffer dumpTree_StringBuffer_String_value = dumpTree_compute(buff, indent);
        dumpTree_StringBuffer_String_visited.remove(_parameters);
        return dumpTree_StringBuffer_String_value;
    }

    private StringBuffer dumpTree_compute(StringBuffer buff, String indent) {
		buff.append(indent);
		buff = dumpTree(buff);
		for (int i = 0; i < getNumChild(); ++i) {
			buff = getChild(i).dumpTree(buff, indent+"  ");
		}
		return buff;
	}

    protected boolean extraInfo_visited = false;
    // Declared in DumpTree.jrag at line 24
 @SuppressWarnings({"unchecked", "cast"})     public String extraInfo() {
        if(extraInfo_visited)
            throw new RuntimeException("Circular definition of attr: extraInfo in class: ");
        extraInfo_visited = true;
        String extraInfo_value = extraInfo_compute();
        extraInfo_visited = false;
        return extraInfo_value;
    }

    private String extraInfo_compute() {  return "";  }

}
