package se.llbit.nbt.test;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import se.llbit.nbt.AnyTag;
import se.llbit.nbt.LongTag;
import se.llbit.nbt.NamedTag;

public class SeedTool {
	
	public static void main(String[] args) {
		
		if (args.length < 3) {
			System.out.println("arguments: <level.dat> <new seed> <output file>");
			System.exit(0);
		}
		
		String fn = args[0];
		Long seed = Long.parseLong(args[1]);
		try {
			System.out.println("loading save: "+fn);
			DataInputStream in = new DataInputStream(new GZIPInputStream(new FileInputStream(fn)));
			AnyTag tag = NamedTag.read(in);
			LongTag seedTag = (LongTag) tag.unpack().get("Data").get("RandomSeed");
			seedTag.setData(seed);
			DataOutputStream out = new DataOutputStream(new GZIPOutputStream(new FileOutputStream(args[2])));
			tag.write(out);
			out.close();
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
