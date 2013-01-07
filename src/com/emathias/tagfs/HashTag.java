package com.emathias.tagfs;

import java.util.Collection;
import java.util.HashSet;

public class HashTag implements Tag {

	private static final long serialVersionUID = 2665561807264538640L;

	private String name;
	private boolean isFile = false;
	private HashSet<String> refs = new HashSet<String>();

	public HashTag(String name) {
		this.name = name;
	}

	public HashTag(String name, boolean isFile) {
		this.name = name;
		this.isFile = isFile;
	}

	@Override
	public String getName() {
		return this.name;
	}

	@Override
	public void setIsFile(boolean isFile) {
		this.isFile = isFile;
	}

	@Override
	public boolean isFile() {
		return this.isFile;
	}

	@Override
	public void addReference(String ref) {
		refs.add(ref);
	}

	@Override
	public void removeReference(String ref) {
		refs.remove(ref);
	}

	@Override
	public boolean containsReference(String tag) {
		return refs.contains(tag);
	}

	@Override
	public String[] getReferences() {
		return refs.toArray(new String[] {});
	}

	@Override
	public Collection<String> getRefs() {
		return refs;
	}
}
