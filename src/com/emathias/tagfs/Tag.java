package com.emathias.tagfs;

import java.io.Serializable;

public interface Tag extends Serializable {

	public String getName();

	public void setIsFile(boolean isFile);

	public boolean isFile();

	public void addReference(Tag ref);

	public void removeReference(Tag ref);

	public boolean containsReference(Tag tag);

	public Tag[] getReferences();
}
