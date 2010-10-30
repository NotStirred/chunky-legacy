package se.llbit.nbt.test;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintStream;
import java.util.zip.GZIPInputStream;

import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

public class NBTDump {
	
	public static void main(String[] args) {
		if (args.length < 1) {
			System.out.println("arguments: <NBT file> <output file>");
		}
		
		String fn = args[0];
		try {
			System.out.println("parsing "+fn);
			DataInputStream in = new DataInputStream(new GZIPInputStream(new FileInputStream(fn)));
			AnyTag tag = NamedTag.read(in);
			System.out.println("writing output to "+args[1]);
			PrintStream out = new PrintStream(new File(args[1]));
			out.print(tag.dumpTree());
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
