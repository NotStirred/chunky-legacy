package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.image.BufferedImage;

import se.llbit.resources.ImageLoader;
import se.llbit.util.ImageTools;

public abstract class Block {
	
	public static final Block unknown = new Block() {
		@Override
		public int getBlockID() {
			return 0x00;
		}
		@Override
		public String getBlockName() {
			return "Unknown Block";
		}
		@Override
		public String getTextureName() {
			return "unknown";
		}
	};
	
	public static final Block air = new Block() {
		@Override
		public int getBlockID() {
			return 0x00;
		}
		@Override
		public String getBlockName() {
			return "Air";
		}
		@Override
		public String getTextureName() {
			return "air";
		}
	};
	
	public static final Block stone = new Block() {
		@Override
		public int getBlockID() {
			return 0x01;
		}
		@Override
		public String getBlockName() {
			return "Stone";
		}
		@Override
		public String getTextureName() {
			return "stone";
		}
	};
	
	public static final Block grass = new Block() {
		@Override
		public int getBlockID() {
			return 0x02;
		}
		@Override
		public String getBlockName() {
			return "Grass";
		}
		@Override
		public String getTextureName() {
			return "grass";
		}
	};
	
	public static final Block dirt = new Block() {
		@Override
		public int getBlockID() {
			return 0x03;
		}
		@Override
		public String getBlockName() {
			return "Dirt";
		}
		@Override
		public String getTextureName() {
			return "dirt";
		}
	};
	
	public static final Block cobblestone = new Block() {
		@Override
		public int getBlockID() {
			return 0x04;
		}
		@Override
		public String getBlockName() {
			return "Cobblestone";
		}
		@Override
		public String getTextureName() {
			return "cobblestone";
		}
	};
	
	public static final Block woodenPlanks = new Block() {
		@Override
		public int getBlockID() {
			return 0x05;
		}
		@Override
		public String getBlockName() {
			return "Wooden Planks";
		}
		@Override
		public String getTextureName() {
			return "wooden-planks";
		}
	};
	
	public static final Block sapling = new Block() {
		@Override
		public int getBlockID() {
			return 0x06;
		}
		@Override
		public String getBlockName() {
			return "Sapling";
		}
		@Override
		public String getTextureName() {
			return "sapling";
		}
	};
	
	public static final Block bedrock = new Block() {
		@Override
		public int getBlockID() {
			return 0x07;
		}
		@Override
		public String getBlockName() {
			return "Bedrock";
		}
		@Override
		public String getTextureName() {
			return "bedrock";
		}
	};
	
	public static final Block water = new Block() {
		@Override
		public int getBlockID() {
			return 0x08;
		}
		@Override
		public String getBlockName() {
			return "Water";
		}
		@Override
		public String getTextureName() {
			return "water";
		}
	};
	
	public static final Block stationaryWater = new Block() {
		@Override
		public int getBlockID() {
			return 0x09;
		}
		@Override
		public String getBlockName() {
			return "Stationary Water";
		}
		@Override
		public String getTextureName() {
			return "water";
		}
	};
	
	public static final Block lava = new Block() {
		@Override
		public int getBlockID() {
			return 0x0A;
		}
		@Override
		public String getBlockName() {
			return "Lava";
		}
		@Override
		public String getTextureName() {
			return "lava";
		}
	};
	
	public static final Block stationaryLava = new Block() {
		@Override
		public int getBlockID() {
			return 0x0B;
		}
		@Override
		public String getBlockName() {
			return "Stationary Lava";
		}
		@Override
		public String getTextureName() {
			return "lava";
		}
	};
	
	public static final Block sand = new Block() {
		@Override
		public int getBlockID() {
			return 0x0C;
		}
		@Override
		public String getBlockName() {
			return "Sand";
		}
		@Override
		public String getTextureName() {
			return "sand";
		}
	};
	
	public static final Block gravel = new Block() {
		@Override
		public int getBlockID() {
			return 0x0D;
		}
		@Override
		public String getBlockName() {
			return "Gravel";
		}
		@Override
		public String getTextureName() {
			return "gravel";
		}
	};
	
	public static final Block goldOre = new Block() {
		@Override
		public int getBlockID() {
			return 0x0E;
		}
		@Override
		public String getBlockName() {
			return "Gold Ore";
		}
		@Override
		public String getTextureName() {
			return "gold-ore";
		}
	};
	
	public static final Block ironOre = new Block() {
		@Override
		public int getBlockID() {
			return 0x0F;
		}
		@Override
		public String getBlockName() {
			return "Iron Ore";
		}
		@Override
		public String getTextureName() {
			return "iron-ore";
		}
	};
	
	public static final Block coalOre = new Block() {
		@Override
		public int getBlockID() {
			return 0x10;
		}
		@Override
		public String getBlockName() {
			return "Coal Ore";
		}
		@Override
		public String getTextureName() {
			return "coal-ore";
		}
	};
	
	public static final Block wood = new Block() {
		@Override
		public int getBlockID() {
			return 0x11;
		}
		@Override
		public String getBlockName() {
			return "Wood Log";
		}
		@Override
		public String getTextureName() {
			return "wood";
		}
	};
	
	public static final Block leaves = new Block() {
		@Override
		public int getBlockID() {
			return 0x12;
		}
		@Override
		public String getBlockName() {
			return "Leaves";
		}
		@Override
		public String getTextureName() {
			return "leaves";
		}
	};
	
	public static final Block sponge = new Block() {
		@Override
		public int getBlockID() {
			return 0x13;
		}
		@Override
		public String getBlockName() {
			return "Sponge";
		}
		@Override
		public String getTextureName() {
			return "sponge";
		}
	};
	
	public static final Block glass = new Block() {
		@Override
		public int getBlockID() {
			return 0x14;
		}
		@Override
		public String getBlockName() {
			return "Glass";
		}
		@Override
		public String getTextureName() {
			return "glass";
		}
	};
	
	public static  final Block lapisLazuliOre = new Block() {
		@Override
		public int getBlockID() {
			return 0x15;
		}
		@Override
		public String getBlockName() {
			return "Lapis Lazuli Ore";
		}
		@Override
		public String getTextureName() {
			return "lapis-lazuli-ore";
		}
	};
	
	public static final Block lapisLazuliBlock = new Block() {
		@Override
		public int getBlockID() {
			return 0x16;
		}
		@Override
		public String getBlockName() {
			return "Lapis Lazuli Block";
		}
		@Override
		public String getTextureName() {
			return "lapis-lazuli-block";
		}
	};
	
	public static final Block dispenser = new Block() {
		@Override
		public int getBlockID() {
			return 0x17;
		}
		@Override
		public String getBlockName() {
			return "Dispenser";
		}
		@Override
		public String getTextureName() {
			return "dispenser";
		}
	};
	
	public static final Block sandstone = new Block() {
		@Override
		public int getBlockID() {
			return 0x18;
		}
		@Override
		public String getBlockName() {
			return "Sandstone";
		}
		@Override
		public String getTextureName() {
			return "sandstone";
		}
	};
	
	public static final Block noteBlock = new Block() {
		@Override
		public int getBlockID() {
			return 0x19;
		}
		@Override
		public String getBlockName() {
			return "Note Block";
		}
		@Override
		public String getTextureName() {
			return "note-block";
		}
	};
	
	public static final Block wool = new Block() {
		@Override
		public int getBlockID() {
			return 0x1A;
		}
		@Override
		public String getBlockName() {
			return "Wool";
		}
		@Override
		public String getTextureName() {
			return "wool";
		}
	};
	
	public static final Block yellowFlower = new Block() {
		@Override
		public int getBlockID() {
			return 0x1B;
		}
		@Override
		public String getBlockName() {
			return "Yellow Flower";
		}
		@Override
		public String getTextureName() {
			return "yellow-flower";
		}
	};
	
	public static final Block redRose = new Block() {
		@Override
		public int getBlockID() {
			return 0x1C;
		}
		@Override
		public String getBlockName() {
			return "Red Rose";
		}
		@Override
		public String getTextureName() {
			return "rose";
		}
	};
	
	public static final Block brownMushroom = new Block() {
		@Override
		public int getBlockID() {
			return 0x1D;
		}
		@Override
		public String getBlockName() {
			return "Brown Mushroom";
		}
		@Override
		public String getTextureName() {
			return "brown-mushroom";
		}
	};
	
	public static final Block redMushroom = new Block() {
		@Override
		public int getBlockID() {
			return 0x1E;
		}
		@Override
		public String getBlockName() {
			return "Red Mushroom";
		}
		@Override
		public String getTextureName() {
			return "red-mushroom";
		}
	};
	
	public static final Block goldBlock = new Block() {
		@Override
		public int getBlockID() {
			return 0x1F;
		}
		@Override
		public String getBlockName() {
			return "Gold Block";
		}
		@Override
		public String getTextureName() {
			return "gold-block";
		}
	};
	
	public static final Block ironBlock = new Block() {
		@Override
		public int getBlockID() {
			return 0x20;
		}
		@Override
		public String getBlockName() {
			return "Iron Block";
		}
		@Override
		public String getTextureName() {
			return "iron-block";
		}
	};
	
	public static final Block doubleStoneSlab = new Block() {
		@Override
		public int getBlockID() {
			return 0x21;
		}
		@Override
		public String getBlockName() {
			return "Double Stone Slab";
		}
		@Override
		public String getTextureName() {
			return "double-stone-slab";
		}
	};
	
	public static final Block stoneSlab = new Block() {
		@Override
		public int getBlockID() {
			return 0x22;
		}
		@Override
		public String getBlockName() {
			return "Stone Slab";
		}
		@Override
		public String getTextureName() {
			return "stone-slab";
		}
	};
	
	public static final Block bricks = new Block() {
		@Override
		public int getBlockID() {
			return 0x23;
		}
		@Override
		public String getBlockName() {
			return "Bricks";
		}
		@Override
		public String getTextureName() {
			return "bricks";
		}
	};
	
	public static final Block tnt = new Block() {
		@Override
		public int getBlockID() {
			return 0x24;
		}
		@Override
		public String getBlockName() {
			return "TNT";
		}
		@Override
		public String getTextureName() {
			return "tnt";
		}
	};
	
	public static final Block bookshelf = new Block() {
		@Override
		public int getBlockID() {
			return 0x25;
		}
		@Override
		public String getBlockName() {
			return "Bookshelf";
		}
		@Override
		public String getTextureName() {
			return "bookshelf";
		}
	};
	
	public static final Block mossStone = new Block() {
		@Override
		public int getBlockID() {
			return 0x26;
		}
		@Override
		public String getBlockName() {
			return "Moss Stone";
		}
		@Override
		public String getTextureName() {
			return "moss-stone";
		}
	};
	
	public static final Block obsidian = new Block() {
		@Override
		public int getBlockID() {
			return 0x27;
		}
		@Override
		public String getBlockName() {
			return "Obsidian";
		}
		@Override
		public String getTextureName() {
			return "obsidian";
		}
	};
	
	public static final Block torch = new Block() {
		@Override
		public int getBlockID() {
			return 0x28;
		}
		@Override
		public String getBlockName() {
			return "Torch";
		}
		@Override
		public String getTextureName() {
			return "torch";
		}
	};
	
	public static final Block fire = new Block() {
		@Override
		public int getBlockID() {
			return 0x29;
		}
		@Override
		public String getBlockName() {
			return "Fire";
		}
		@Override
		public String getTextureName() {
			return "fire";
		}
	};
	
	public static final Block monsterSpawner = new Block() {
		@Override
		public int getBlockID() {
			return 0x2A;
		}
		@Override
		public String getBlockName() {
			return "Monster Spawner";
		}
		@Override
		public String getTextureName() {
			return "spawner";
		}
	};
	
	public static final Block woodenStairs = new Block() {
		@Override
		public int getBlockID() {
			return 0x2B;
		}
		@Override
		public String getBlockName() {
			return "Wooden Stairs";
		}
		@Override
		public String getTextureName() {
			return "wooden-stairs";
		}
	};
	
	public static final Block chest = new Block() {
		@Override
		public int getBlockID() {
			return 0x2C;
		}
		@Override
		public String getBlockName() {
			return "Chest";
		}
		@Override
		public String getTextureName() {
			return "chest";
		}
	};
	
	public static final Block redstoneWire = new Block() {
		@Override
		public int getBlockID() {
			return 0x2D;
		}
		@Override
		public String getBlockName() {
			return "Redstone Wire";
		}
		@Override
		public String getTextureName() {
			return "redstone-wire-off-intersect";
		}
	};
	
	public static final Block diamondOre = new Block() {
		@Override
		public int getBlockID() {
			return 0x2E;
		}
		@Override
		public String getBlockName() {
			return "Diamond Ore";
		}
		@Override
		public String getTextureName() {
			return "diamond-ore";
		}
	};
	
	public static final Block diamondBlock = new Block() {
		@Override
		public int getBlockID() {
			return 0x2F;
		}
		@Override
		public String getBlockName() {
			return "Diamond Block";
		}
		@Override
		public String getTextureName() {
			return "diamond-block";
		}
	};
	
	public static final Block workbench = new Block() {
		@Override
		public int getBlockID() {
			return 0x30;
		}
		@Override
		public String getBlockName() {
			return "Workbench";
		}
		@Override
		public String getTextureName() {
			return "workbench";
		}
	};
	
	public static final Block crops = new Block() {
		@Override
		public int getBlockID() {
			return 0x31;
		}
		@Override
		public String getBlockName() {
			return "Crops";
		}
		@Override
		public String getTextureName() {
			return "wheat";
		}
	};
	
	public static final Block soil = new Block() {
		@Override
		public int getBlockID() {
			return 0x32;
		}
		@Override
		public String getBlockName() {
			return "Soil";
		}
		@Override
		public String getTextureName() {
			return "soil";
		}
	};
	
	public static final Block furnace = new Block() {
		@Override
		public int getBlockID() {
			return 0x33;
		}
		@Override
		public String getBlockName() {
			return "Furnace";
		}
		@Override
		public String getTextureName() {
			return "furnace";
		}
	};
	
	public static final Block burningFurnace = new Block() {
		@Override
		public int getBlockID() {
			return 0x34;
		}
		@Override
		public String getBlockName() {
			return "Burning Furnace";
		}
		@Override
		public String getTextureName() {
			return "furnace-lit";
		}
	};
	
	public static final Block signPost = new Block() {
		@Override
		public int getBlockID() {
			return 0x35;
		}
		@Override
		public String getBlockName() {
			return "Sign Post";
		}
		@Override
		public String getTextureName() {
			return "sign-post";
		}
	};
	
	public static final Block woodenDoor = new Block() {
		@Override
		public int getBlockID() {
			return 0x36;
		}
		@Override
		public String getBlockName() {
			return "Wooden Door";
		}
		@Override
		public String getTextureName() {
			return "wooden-door";
		}
	};
	
	public static final Block ladder = new Block() {
		@Override
		public int getBlockID() {
			return 0x37;
		}
		@Override
		public String getBlockName() {
			return "Ladder";
		}
		@Override
		public String getTextureName() {
			return "ladder";
		}
	};
	
	public static final Block minecartTracks = new Block() {
		@Override
		public int getBlockID() {
			return 0x38;
		}
		@Override
		public String getBlockName() {
			return "Minecart Tracks";
		}
		@Override
		public String getTextureName() {
			return "minecart-track";
		}
	};
	
	public static final Block stoneStairs = new Block() {
		@Override
		public int getBlockID() {
			return 0x39;
		}
		@Override
		public String getBlockName() {
			return "Stone Stairs";
		}
		@Override
		public String getTextureName() {
			return "stone-stairs";
		}
	};
	
	public static final Block wallSign = new Block() {
		@Override
		public int getBlockID() {
			return 0x3A;
		}
		@Override
		public String getBlockName() {
			return "Wall Sign";
		}
		@Override
		public String getTextureName() {
			return "wall-sign";
		}
	};
	
	public static final Block lever = new Block() {
		@Override
		public int getBlockID() {
			return 0x3B;
		}
		@Override
		public String getBlockName() {
			return "Lever";
		}
		@Override
		public String getTextureName() {
			return "lever";
		}
	};
	
	public static final Block stonePressurePlate = new Block() {
		@Override
		public int getBlockID() {
			return 0x3C;
		}
		@Override
		public String getBlockName() {
			return "Stone Pressure Plate";
		}
		@Override
		public String getTextureName() {
			return "stone-pressure-plate";
		}
	};
	
	public static final Block ironDoor = new Block() {
		@Override
		public int getBlockID() {
			return 0x3D;
		}
		@Override
		public String getBlockName() {
			return "Iron Door";
		}
		@Override
		public String getTextureName() {
			return "iron-door";
		}
	};
	
	public static final Block woodenPressurePlate = new Block() {
		@Override
		public int getBlockID() {
			return 0x3E;
		}
		@Override
		public String getBlockName() {
			return "Wooden Pressure Plate";
		}
		@Override
		public String getTextureName() {
			return "wooden-pressure-plate";
		}
	};
	
	public static final Block redstoneOre = new Block() {
		@Override
		public int getBlockID() {
			return 0x3F;
		}
		@Override
		public String getBlockName() {
			return "Redstone Ore";
		}
		@Override
		public String getTextureName() {
			return "redstone-ore";
		}
	};
	
	public static final Block glowingRedstoneOre = new Block() {
		@Override
		public int getBlockID() {
			return 0x40;
		}
		@Override
		public String getBlockName() {
			return "Glowing Redstone Ore";
		}
		@Override
		public String getTextureName() {
			return "redstone-ore";
		}
	};
	
	public static final Block redstoneTorchOff = new Block() {
		@Override
		public int getBlockID() {
			return 0x41;
		}
		@Override
		public String getBlockName() {
			return "Redstone Torch (off)";
		}
		@Override
		public String getTextureName() {
			return "redstone-torch-off";
		}
	};
	
	public static final Block redstoneTorchOn = new Block() {
		@Override
		public int getBlockID() {
			return 0x42;
		}
		@Override
		public String getBlockName() {
			return "Redstone Torch (on)";
		}
		@Override
		public String getTextureName() {
			return "redstone-torch-on";
		}
	};
	
	public static final Block stoneButton = new Block() {
		@Override
		public int getBlockID() {
			return 0x43;
		}
		@Override
		public String getBlockName() {
			return "Stone Button";
		}
		@Override
		public String getTextureName() {
			return "stone-button";
		}
	};
	
	public static final Block snow = new Block() {
		@Override
		public int getBlockID() {
			return 0x44;
		}
		@Override
		public String getBlockName() {
			return "Snow";
		}
		@Override
		public String getTextureName() {
			return "snow";
		}
	};
	
	public static final Block ice = new Block() {
		@Override
		public int getBlockID() {
			return 0x45;
		}
		@Override
		public String getBlockName() {
			return "Ice";
		}
		@Override
		public String getTextureName() {
			return "ice";
		}
	};
	
	public static final Block snowBlock = new Block() {
		@Override
		public int getBlockID() {
			return 0x46;
		}
		@Override
		public String getBlockName() {
			return "Snow Block";
		}
		@Override
		public String getTextureName() {
			return "snow";
		}
	};
	
	public static final Block cactus = new Block() {
		@Override
		public int getBlockID() {
			return 0x47;
		}
		@Override
		public String getBlockName() {
			return "Cactus";
		}
		@Override
		public String getTextureName() {
			return "cactus";
		}
	};
	
	public static final Block clay = new Block() {
		@Override
		public int getBlockID() {
			return 0x48;
		}
		@Override
		public String getBlockName() {
			return "Clay";
		}
		@Override
		public String getTextureName() {
			return "clay";
		}
	};
	
	public static final Block sugarCane = new Block() {
		@Override
		public int getBlockID() {
			return 0x49;
		}
		@Override
		public String getBlockName() {
			return "Sugar Cane";
		}
		@Override
		public String getTextureName() {
			return "sugar-canes";
		}
	};
	
	public static final Block jukebox = new Block() {
		@Override
		public int getBlockID() {
			return 0x4A;
		}
		@Override
		public String getBlockName() {
			return "Jukebox";
		}
		@Override
		public String getTextureName() {
			return "jukebox";
		}
	};
	
	public static final Block fence = new Block() {
		@Override
		public int getBlockID() {
			return 0x4B;
		}
		@Override
		public String getBlockName() {
			return "Fence";
		}
		@Override
		public String getTextureName() {
			return "fence";
		}
	};
	
	public static final Block pumpkin = new Block() {
		@Override
		public int getBlockID() {
			return 0x4C;
		}
		@Override
		public String getBlockName() {
			return "Pumpkin";
		}
		@Override
		public String getTextureName() {
			return "pumpkin";
		}
	};
	
	public static final Block netherrack = new Block() {
		@Override
		public int getBlockID() {
			return 0x4D;
		}
		@Override
		public String getBlockName() {
			return "Netherrack";
		}
		@Override
		public String getTextureName() {
			return "netherrack";
		}
	};
	
	public static final Block soulSand = new Block() {
		@Override
		public int getBlockID() {
			return 0x4E;
		}
		@Override
		public String getBlockName() {
			return "Soul Sand";
		}
		@Override
		public String getTextureName() {
			return "soul-sand";
		}
	};

	public static final Block glowstone = new Block() {
		@Override
		public int getBlockID() {
			return 0x4F;
		}
		@Override
		public String getBlockName() {
			return "Glowstone";
		}
		@Override
		public String getTextureName() {
			return "glowstone";
		}
	};
	
	public static final Block portal = new Block() {
		@Override
		public int getBlockID() {
			return 0x50;
		}
		@Override
		public String getBlockName() {
			return "Portal";
		}
		@Override
		public String getTextureName() {
			return "nether-portal";
		}
	};
	
	public static final Block jackOLantern = new Block() {
		@Override
		public int getBlockID() {
			return 0x51;
		}
		@Override
		public String getBlockName() {
			return "Jack-O-Lantern";
		}
		@Override
		public String getTextureName() {
			return "jack-o-lantern";
		}
	};
	
	public static final Block cake = new Block() {
		@Override
		public int getBlockID() {
			return 0x52;
		}
		@Override
		public String getBlockName() {
			return "Cake Block";
		}
		@Override
		public String getTextureName() {
			return "cake";
		}
	};
	
	/**
	 * Block ID to Block object table.
	 */
	public static final Block[] idtbl = new Block[] {
		/*		0     1     2     3     4     5     6     7     8     9     A     B     C     D     E     F   */
		/*0*/	air, stone,   grass,   dirt,   cobblestone,   woodenPlanks,   sapling,   bedrock, water, stationaryWater,   lava,   stationaryLava,   sand,   gravel,   goldOre,   ironOre,
		/*1*/	coalOre,   wood,   leaves,   sponge,   glass, lapisLazuliOre, lapisLazuliBlock, dispenser, sandstone, noteBlock, unknown, unknown, unknown, unknown, unknown, unknown,
		/*2*/	unknown, unknown, unknown, unknown, wool, yellowFlower,   redRose,   brownMushroom,   redMushroom,   goldBlock,   ironBlock,   doubleStoneSlab,   stoneSlab,   bricks,   tnt,   bookshelf,
		/*3*/	mossStone,   obsidian,   torch,   fire,   monsterSpawner,   woodenStairs,   chest,   redstoneWire,   diamondOre,   diamondBlock, workbench,   crops,   soil,   furnace,   burningFurnace,   signPost,
		/*4*/	woodenDoor,   ladder, minecartTracks,   stoneStairs,   wallSign,   lever,   stonePressurePlate,   ironDoor,   woodenPressurePlate,   redstoneOre,   glowingRedstoneOre,   redstoneTorchOff,   redstoneTorchOn,   stoneButton,   snow,   ice,
		/*5*/	snowBlock,   cactus,   clay,   sugarCane,   jukebox,   fence,   pumpkin,   netherrack,   soulSand,   glowstone,   portal,   jackOLantern, cake
	};
	
	private boolean isCached = false;
	private BufferedImage texture;
	private Color avgColor;
	private int avgRGB;

	/**
 	 * The block ID.
 	 *
 	 * @return Block ID
 	 */
	public abstract int getBlockID();
	
	/**
	 * The name of the block.
	 * 
	 * @return
	 */
	public abstract String getBlockName();
	
	/**
	 * The name of the texture file for the block, without
	 * file type extension. All block textures are assumed
	 * to be PNG files.
	 * 
	 * @return
	 */
	public abstract String getTextureName();
	
	/**
	 * Get the texture for the block.
	 * 
	 * @return block texture
	 */
	public BufferedImage getTexture() {
		updateCache();
		return texture;
	}
	
	/**
	 * Get the average color for the block texture.
	 * 
	 * @return average color
	 */
	public Color getAvgColor() {
		updateCache();
		return avgColor;
	}
	
	/**
	 * Get the average color for the block texture as an
	 * RGB value.
	 * 
	 * @return average color (RGB)
	 */
	public int getAvgRGB() {
		updateCache();
		return avgRGB;
	}
	
	/**
	 * Load the block texture.
	 */
	private synchronized void updateCache() {
		if (!isCached) {
			isCached = true;
			texture = ImageLoader.instance.get("tiles/"+getTextureName()+".png");
			avgColor = ImageTools.getAvgColor(texture);
			avgRGB = avgColor.getRGB();
		}
	}
	
	@Override
	public String toString() {
		return getBlockName();
	}

}
