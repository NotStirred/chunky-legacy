package se.llbit.chunky.nbttest;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintStream;
import java.util.zip.GZIPInputStream;

import se.llbit.chunky.nbt.AnyTag;
import se.llbit.chunky.nbt.NamedTag;

public class NBTTest {
	
	public static void main(String[] args) {
		String fn = "test.chunk";
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(new FileInputStream(fn)));
			AnyTag tag = NamedTag.read(in);
			PrintStream out = new PrintStream(new File("output.test"));
			out.print(tag.dumpTree());
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}

}
