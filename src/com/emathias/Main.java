package com.emathias;

import com.emathias.tagfs.TestFS;

import net.fusejna.FuseException;
import net.fusejna.FuseFilesystem;

public class Main {
	public static void main(String[] args) {

		if (args.length != 2) {
			System.out.println("Usage: TestFS [mountpoint] [save directory]");
		}

		String mountDir = args[0];
		String filesDir = args[1];

		FuseFilesystem fs = new TestFS(mountDir, filesDir);

		try {
			fs.mount(mountDir);
		} catch (FuseException e) {
			e.printStackTrace();
		}
	}
}
