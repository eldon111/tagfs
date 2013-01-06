package com.emathias.tagfs;

import java.io.Serializable;

public interface FileIndex extends Serializable {

	public TestFSFile getFile(String filename);
}
