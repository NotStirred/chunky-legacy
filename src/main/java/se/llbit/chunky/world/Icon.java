package se.llbit.chunky.world;

import se.llbit.resources.ImageLoader;

public class Icon extends Texture {
	public static final Icon bed = new Icon("bed");
	public static final Icon cake = new Icon("cake");
	public static final Icon cauldron = new Icon("cauldron");
	public static final Icon fence = new Icon("fence");
	public static final Icon ironDoor = new Icon("iron-door");
	public static final Icon lever = new Icon("lever");
	public static final Icon noteBlock = new Icon("note-block");
	public static final Icon signPost = new Icon("sign-post");
	public static final Icon stoneButton = new Icon("stone-button");
	public static final Icon stonePressurePlate = new Icon("stone-pressure-plate");
	public static final Icon stoneBrickStairs = new Icon("stone-brick-stairs");
	public static final Icon stoneStairs = new Icon("stone-stairs");
	public static final Icon wallSign = new Icon("wall-sign");
	public static final Icon woodenDoor = new Icon("wooden-door");
	public static final Icon woodenPressurePlate = new Icon("wooden-pressure-plate");
	public static final Icon woodenStairs = new Icon("wooden-stairs");

	public Icon(String resourceName) {
		setTexture(ImageLoader.get("icons/" + resourceName + ".png"));
	}
}
