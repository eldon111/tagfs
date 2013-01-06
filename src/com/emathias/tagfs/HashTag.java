package com.emathias.tagfs;

import java.util.HashSet;

public class HashTag implements Tag {

	private static final long serialVersionUID = 2665561807264538640L;

	private String name;
	private boolean isFile = false;
	private HashSet<Tag> refs = new HashSet<Tag>();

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
	public void addReference(Tag ref) {
		refs.add(ref);
	}

	@Override
	public void removeReference(Tag ref) {
		refs.remove(ref);
	}

	@Override
	public boolean containsReference(Tag tag) {
		return false;
	}

	@Override
	public Tag[] getReferences() {
		return (Tag[]) refs.toArray();
	}
}
