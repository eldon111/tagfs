package com.emathias.tagfs;

import java.util.HashMap;

public class HashFileIndex implements FileIndex {

	private static final long serialVersionUID = -2377592642960166408L;

	private final String filesPath;
	private HashMap<String, TestFSFile> files = new HashMap<String, TestFSFile>();

	public HashFileIndex(String filesPath) {
		this.filesPath = filesPath;
	}

	@Override
	public TestFSFile getFile(String filename) {
		TestFSFile fsFile = files.get(filename);
		if (fsFile == null) {
			fsFile = new TestFSFile(filesPath + "/" + filename);
			files.put(filename, fsFile);
		}
		return fsFile;
	}
}
