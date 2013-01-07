package com.emathias.tagfs;

import java.util.HashMap;

public class HashTagIndex implements TagIndex {

	private static final long serialVersionUID = -5417013910239119157L;

	private HashMap<String, Tag> tags = new HashMap<String, Tag>();

	@Override
	public Tag addTag(String tagString) {
		Tag t = new HashTag(tagString);
		tags.put(tagString, t);
		return t;
	}

	@Override
	public Tag addTag(String tag, boolean isFile) {
		Tag t = new HashTag(tag, isFile);
		tags.put(tag, t);
		return t;
	}

	@Override
	public void removeTag(String tagString) {
		// if tag is a 'dir' we need to remove all references to it
		// Tag tagToRemove = getTag(tagString);
		// if (!tagToRemove.isFile()) {
		for (Tag t : tags.values()) {
			t.removeReference(tagString);
		}
		// }
		tags.remove(tagString);
	}

	@Override
	public boolean containsTag(String tagString) {
		return tags.containsKey(tagString);
	}

	@Override
	public Tag getTag(String tagString) {
		return tags.get(tagString);
	}

	@Override
	public Tag[] getTags(String... tagStrings) {
		Tag[] retVal = new Tag[tagStrings.length];
		for (int i = 0; i < tagStrings.length; i++) {
			retVal[i] = tags.get(tagStrings[i]);
		}
		return retVal;
	}

	@Override
	public String[] getAllTagNames() {
		return tags.keySet().toArray(new String[] {});
	}

	@Override
	public String[] findReferencesTo(String tagString) {
		// List<Tag> tagList = new ArrayList<Tag>();
		// Tag tagToFind = getTag(tagString);
		// for (Tag t : tags.values()) {
		// if (t.containsReference(tagToFind))
		// tagList.add(t);
		// }
		// return (Tag[]) tagList.toArray();
		return getTag(tagString).getReferences();
	}

	@Override
	public void printInfo() {
		for (Tag t : tags.values()) {
			System.out.println(t.getName());
			for (String s : t.getReferences())
				System.out.println("\tRef: " + s);
		}
	}
}
