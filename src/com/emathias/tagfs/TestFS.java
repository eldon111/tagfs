package com.emathias.tagfs;

import java.io.File;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;

import net.fusejna.DirectoryFiller;
import net.fusejna.ErrorCodes;
import net.fusejna.StructFuseFileInfo.FileInfoWrapper;
import net.fusejna.StructStat.StatWrapper;
import net.fusejna.StructStatvfs.StatvfsWrapper;
import net.fusejna.types.TypeMode.ModeWrapper;
import net.fusejna.types.TypeMode.NodeType;
import net.fusejna.util.FuseFilesystemAdapterAssumeImplemented;

public class TestFS extends FuseFilesystemAdapterAssumeImplemented {

	@SuppressWarnings("unused")
	private final String mountPath;
	private final String filesPath;

	private TagIndex tagIndex;
	private FileIndex fileIndex;

	public TestFS(String mountPath, String filesPath) {
		this.mountPath = mountPath;
		this.filesPath = filesPath;
		tagIndex = new HashTagIndex();
		fileIndex = new HashFileIndex(filesPath);
	}

	private String getFilename(String path) {
		return path.substring(path.lastIndexOf("/") + 1);
	}

	private String[] getTagNamesFromPath(String path) {
		if (path.equals("/")) {
			return new String[] {};
		}
		// Tag[] tagRefs=tags.getTags(path.substring(1).split("/"));
		return path.substring(1).split("/");
	}

	private String[] getFolderTagNamesFromPath(String path) {
		if (path.equals("/")) {
			return new String[] {};
		}
		String[] allTags = path.substring(1).split("/");
		return Arrays.copyOfRange(allTags, 0, allTags.length - 1);
	}

	@Override
	public int access(String path, int access) {
		System.out.println("Access");
		return 0;
	}

	@Override
	public int write(String path, ByteBuffer buf, long bufSize,
			long writeOffset, FileInfoWrapper wrapper) {
		// System.out.println("Write : " + path);

		return fileIndex.getFile(getFilename(path)).write(buf, bufSize,
				writeOffset, wrapper);
	}

	@Override
	public int create(String path, ModeWrapper mode, FileInfoWrapper info) {
		System.out.println("Create");

		String filename = getFilename(path);

		Tag newTag;
		if (tagIndex.containsTag(filename)) {
			newTag = tagIndex.getTag(filename);
		} else {
			newTag = tagIndex.addTag(filename, true);
			if (fileIndex.getFile(filename).create(mode, info) != 0)
				return -ErrorCodes.EACCES;
		}

		Tag[] tagRefs = tagIndex.getTags(getFolderTagNamesFromPath(path));
		for (Tag tagRef : tagRefs) {
			newTag.addReference(tagRef.getName());
			tagRef.addReference(newTag.getName());
		}

		return 0;
	}

	@Override
	public int getattr(final String path, final StatWrapper stat) {
		System.out.println("GetAttr : " + path);

		String filename = getFilename(path);

		if (path != null) {

			if (path.contains("???")) {
				tagIndex.printInfo();
				return -ErrorCodes.ENOENT;
			}

			if (path.equals("/")) {
				stat.setMode(NodeType.DIRECTORY, true, true, true, true, false,
						true, true, false, true);
				return 0;
			}
			if (!tagIndex.containsTag(filename)) {
				System.out.println("\tTag does not exist yet");

				return -ErrorCodes.ENOENT;
			}
			if (tagIndex.getTag(filename).isFile()) {
				System.out.println("\tThis is a file");

				String[] tagNames = getFolderTagNamesFromPath(path);
				for (String tagName : tagNames) {
					if (!tagIndex.getTag(filename).containsReference(tagName))
						return -ErrorCodes.ENOENT;
				}
				return fileIndex.getFile(filename).getattr(stat);
			} else {
				System.out.println("\tThis is a dir");
				stat.setMode(NodeType.DIRECTORY, true, true, true, true, false,
						true, true, false, true);
				return 0;
			}
			// return 0;
		}

		return -ErrorCodes.ENOENT;
	}

	@Override
	public int readdir(final String path, final DirectoryFiller filler) {
		System.out.println("ReadDir : " + path);

		if (path == null) {
			return -ErrorCodes.ENOENT;
		}

		final String[] dirNames = getTagNamesFromPath(path);
		Collection<String> fileNames = new HashSet<String>();

		if (dirNames.length == 0) { // root dir
			filler.add(tagIndex.getAllTagNames());
			return 0;
		} else {
			fileNames.addAll(tagIndex.getTag(dirNames[0]).getRefs());

			for (int i = 1; i < dirNames.length; i++) {
				Iterator<String> it = fileNames.iterator();
				while (it.hasNext()) {
					String file = it.next();
					if (!tagIndex.getTag(dirNames[i]).containsReference(file)) {
						it.remove();
					}
				}
				if (fileNames.isEmpty()) {
					return 0;
				}
			}
		}

		// get directories to display
		HashSet<String> dirs = new HashSet<String>();
		for (String fileName : fileNames) {
			dirs.addAll(tagIndex.getTag(fileName).getRefs());
		}
		for (String dirName : dirNames) { // remove tags we are already under
			dirs.remove(dirName);
		}

		filler.add(dirs);
		filler.add(fileNames);

		return 0;
	}

	@Override
	public int read(String path, ByteBuffer buffer, long size, long offset,
			FileInfoWrapper info) {
		System.out.println("Read : " + path);

		// File file = new File(filesPath + getFilename(path));
		// FileInputStream is;
		//
		// final int bytesToRead = (int) Math.min(file.length() - offset, size);
		// final byte[] in = new byte[bytesToRead];
		//
		// try {
		// is = new FileInputStream(file);
		// is.skip(offset);
		// is.read(in);
		// is.close();
		//
		// buffer.put(in);
		//
		// System.out.println(buffer.remaining());
		// System.out.println(Arrays.toString(in));
		// System.out.println("Example byte: " + buffer.get(2));
		// } catch (IOException e) {
		//
		// }

		// return bytesToRead;
		return fileIndex.getFile(getFilename(path)).read(buffer, size, offset,
				info);
	}

	@Override
	public int bmap(String path, FileInfoWrapper info) {
		System.out.println("bmap");
		return super.bmap(path, info);
	}

	@Override
	public int chmod(String path, ModeWrapper mode) {
		System.out.println("chmod");
		return super.chmod(path, mode);
	}

	@Override
	public int chown(String path, long uid, long gid) {
		System.out.println("chown");
		return super.chown(path, uid, gid);
	}

	@Override
	public int fgetattr(String path, StatWrapper stat, FileInfoWrapper info) {
		System.out.println("fgetattr");
		return super.fgetattr(path, stat, info);
	}

	@Override
	public int flush(String path, FileInfoWrapper info) {
		System.out.println("flush");
		return fileIndex.getFile(getFilename(path)).flush(info);
	}

	@Override
	public int fsync(String path, FileInfoWrapper info) {
		System.out.println("fsync");
		return super.fsync(path, info);
	}

	@Override
	public int fsyncdir(String path, FileInfoWrapper info) {
		System.out.println("fsyncdir");
		return super.fsyncdir(path, info);
	}

	@Override
	public int ftruncate(String path, long offset, FileInfoWrapper info) {
		System.out.println("ftruncate");
		return super.ftruncate(path, offset, info);
	}

	@Override
	public int link(String path, String target) {
		System.out.println("link");
		return super.link(path, target);
	}

	@Override
	public int mkdir(String path, ModeWrapper mode) {
		System.out.println("mkdir");

		// TODO add applicable tags
		// tags.addTag(filename);
		String[] newTags = path.substring(1).split("/");
		for (String s : newTags) {
			tagIndex.addTag(s);
		}

		return fileIndex.getFile(getFilename(path)).mkdir(mode);
	}

	@Override
	public int mknod(String path, ModeWrapper mode, long dev) {
		System.out.println("mknod");

		String filename = getFilename(path);
		// File newFile = new File(filesPath + filename);
		//
		// try {
		// newFile.createNewFile();
		// } catch (IOException e) {
		// e.printStackTrace();
		// }

		fileIndex.getFile(filename).mknod(mode, dev);

		tagIndex.addTag(filename, true);

		return 0;
	}

	@Override
	public void onMount(File mountPoint) {
		System.out.println("onMount");
		super.onMount(mountPoint);
	}

	@Override
	public int open(String path, FileInfoWrapper info) {
		System.out.println("open");

		fileIndex.getFile(getFilename(path)).open(info);

		// String filename = getFilename(path);
		// File newFile = new File(filesPath + filename);
		//
		// try {
		// if (newFile.exists())
		// newFile.delete();
		// newFile.createNewFile();
		// } catch (IOException e) {
		// e.printStackTrace();
		// }
		//
		// tags.addTag(filename, true);

		return 0;

		// return super.open(path, info);
	}

	@Override
	public int opendir(String path, FileInfoWrapper info) {
		System.out.println("opendir");
		return super.opendir(path, info);
	}

	@Override
	public int readlink(String path, ByteBuffer buffer, long size) {
		System.out.println("readlink");
		return super.readlink(path, buffer, size);
	}

	@Override
	public int release(String path, FileInfoWrapper info) {
		System.out.println("release");
		return fileIndex.getFile(getFilename(path)).release(info);
	}

	@Override
	public int releasedir(String path, FileInfoWrapper info) {
		System.out.println("releasedir");
		return super.releasedir(path, info);
	}

	@Override
	public int rename(String path, String newName) {
		System.out.println("rename");
		return super.rename(path, newName);
	}

	@Override
	public int rmdir(String path) {
		System.out.println("rmdir");
		return super.rmdir(path);
	}

	@Override
	public int statfs(String path, StatvfsWrapper wrapper) {
		System.out.println("statfs");
		return super.statfs(path, wrapper);
	}

	@Override
	public int symlink(String path, String target) {
		System.out.println("symlink");
		return super.symlink(path, target);
	}

	@Override
	public int truncate(String path, long offset) {
		System.out.println("truncate");
		return fileIndex.getFile(getFilename(path)).truncate(offset);
	}

	@Override
	public int unlink(String path) {
		System.out.println("unlink");
		final String filename = getFilename(path);
		final Tag file = tagIndex.getTag(filename);
		for (String s : file.getRefs()) {
			tagIndex.getTag(s).removeReference(filename);
		}
		tagIndex.removeTag(filename);
		return fileIndex.getFile(filename).unlink();
	}
}
