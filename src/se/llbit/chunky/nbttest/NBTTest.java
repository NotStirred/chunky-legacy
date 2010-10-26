package se.llbit.chunky.nbttest;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.zip.GZIPInputStream;

import se.llbit.chunky.nbt.AnyTag;
import se.llbit.chunky.nbt.NamedTag;

public class NBTTest {
	
	public static void main(String[] args) {
		String fn = "test.chunk";
		try {
			System.out.println("parsing test.chunk");
			DataInputStream in = new DataInputStream(new GZIPInputStream(new FileInputStream(fn)));
			AnyTag tag = NamedTag.read(in);
			PrintStream out = new PrintStream(new File("output.test"));
			out.print(tag.unpack().get("Level").dumpTree());
			DataOutputStream dos = new DataOutputStream(new FileOutputStream("blocks.test"));
			Object blocks = tag.unpack().get("Level").get("Blocks").payload();
			if (blocks instanceof byte[])
				dos.write((byte[])blocks);
			else
				dos.writeUTF("could not find block data");
			System.out.println("done");
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}

}
