package com.emathias.tagfs;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

import net.fusejna.ErrorCodes;
import net.fusejna.StructFuseFileInfo.FileInfoWrapper;
import net.fusejna.StructStat.StatWrapper;
import net.fusejna.types.TypeMode.ModeWrapper;
import net.fusejna.types.TypeMode.NodeType;

public class TestFSFile {

	final File file;
	FileChannel ch;

	public TestFSFile(String path) {
		file = new File(path);
	}

	public String getPath() {
		return file.getPath();
	}

	public int getattr(final StatWrapper stat) {

		stat.setMode(NodeType.FILE, true, true, false, true, false, false,
				true, false, false);
		// try {
		// Set<PosixFilePermission> perms = Files.getPosixFilePermissions(
		// file.toPath(), LinkOption.NOFOLLOW_LINKS);
		// for (PosixFilePermission p : perms) {
		// }
		// } catch (IOException e) {
		// }

		// TODO need to specify file size for reading (and other stuff
		// probably) to work
		stat.size(file.length());

		return 0;
	}

	public int create(ModeWrapper mode, FileInfoWrapper info) {

		mknod(mode, 0);
		return open(info);
	}

	public int mknod(ModeWrapper mode, long dev) {

		if (file.exists())
			file.delete();

		try {
			file.createNewFile();
		} catch (IOException e) {
			e.printStackTrace();
			return -ErrorCodes.EACCES;
		}

		return 0;
	}

	public int open(FileInfoWrapper info) {

		try {
			ch = FileChannel.open(file.toPath(), StandardOpenOption.READ,
					StandardOpenOption.WRITE);
		} catch (IOException e) {
			e.printStackTrace();
		}

		if (ch.isOpen()) {
			return 0;
		} else {
			return -ErrorCodes.EACCES;
		}
	}

	public int read(ByteBuffer buffer, long size, long offset,
			FileInfoWrapper info) {

		final int bytesToRead = (int) Math.min(file.length() - offset, size);

		try {
			ch.position(offset);
			ch.read(buffer);
		} catch (IOException e) {
		}

		return bytesToRead;
	}

	public int write(ByteBuffer buf, long bufSize, long writeOffset,
			FileInfoWrapper wrapper) {

		try {
			ch.position(writeOffset);
			ch.write(buf);
		} catch (IOException e) {
			return 0;
		}

		return (int) bufSize;
	}

	public int flush(FileInfoWrapper info) {
		return 0;
	}

	public int release(FileInfoWrapper info) {
		try {
			ch.close();
		} catch (IOException e) {
		}

		return 0;
	}

	public int truncate(long offset) {
		try {
			ch.truncate(offset);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return 0;
	}

	public int mkdir(ModeWrapper mode) {
		file.mkdir();
		return 0;
	}
	
	// rm
	public int unlink() {
		file.delete();
		return 0;
	}
}
