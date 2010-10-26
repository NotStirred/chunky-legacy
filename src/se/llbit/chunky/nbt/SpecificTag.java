
package se.llbit.chunky.nbt;
import java.io.DataInputStream;import java.io.IOException;



public abstract class SpecificTag extends AnyTag implements Cloneable {
    public void flushCache() {
        super.flushCache();
    }
    public void flushCollectionCache() {
        super.flushCollectionCache();
    }
     @SuppressWarnings({"unchecked", "cast"})  public SpecificTag clone() throws CloneNotSupportedException {
        SpecificTag node = (SpecificTag)super.clone();
        return node;
    }
    // Declared in NBT.jadd at line 22


	public static SpecificTag read(byte type, DataInputStream in) {
		switch (type) {
			case 1:
				return ByteTag.read(in);
			case 2:
				return ShortTag.read(in);
			case 3:
				return IntTag.read(in);
			case 4:
				return LongTag.read(in);
			case 5:
				return FloatTag.read(in);
			case 6:
				return DoubleTag.read(in);
			case 7:
				return ByteArrayTag.read(in);
			case 8:
				return StringTag.read(in);
			case 9:
				return ListTag.read(in);
			case 10:
				return CompoundTag.read(in);
			default:
				return new ErrorTag("Unknown tag type: "+type);
		}
	}

    // Declared in NBT.ast at line 3
    // Declared in NBT.ast line 7

    public SpecificTag() {
        super();


    }

    // Declared in NBT.ast at line 9


  protected int numChildren() {
    return 0;
  }

}
