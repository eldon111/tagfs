package com.emathias.tagfs;

import java.io.Serializable;
import java.util.Collection;

public interface Tag extends Serializable {

	public String getName();

	public void setIsFile(boolean isFile);

	public boolean isFile();

	public void addReference(String ref);

	public void removeReference(String ref);

	public boolean containsReference(String tag);

	public String[] getReferences();

	public Collection<String> getRefs();
}
