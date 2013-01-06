package com.emathias.tagfs;

import java.io.Serializable;

public interface TagIndex extends Serializable {

	public Tag addTag(String tagString);

	public Tag addTag(String tag, boolean isFile);

	public void removeTag(String tagString);

	public boolean containsTag(String tagString);

	public Tag getTag(String tagString);

	public Tag[] getTags(String... tagStrings);

	public Tag[] getAllTags();

	public Tag[] findReferencesTo(String tagString);
}
