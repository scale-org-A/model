package com.ikas.ai.common.utils;

import cn.hutool.core.util.IdUtil;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * IO工具类。
 *
 */
public class IOUtil {
	public static final String CHARSET_UTF_8 = "UTF-8";

	public static final String CHARSET_ISO_8859_1 = "ISO-8859-1";

	public static final String PATH_SEPARATOR = File.separator;

	/**
	 * 斜杠（/）路径分隔符
	 */
	public static final String PATH_SEPARATOR_SLASH = "/";

	/**
	 * 反斜杠（\）路径分隔符
	 */
	public static final String PATH_SEPARATOR_BACK_SLASH = "\\";



	private IOUtil()
	{
		throw new UnsupportedOperationException();
	}

	/**
	 * 从输入流读字符串。
	 * 
	 * @param in
	 * @param encoding
	 * @param closeIn
	 * @return
	 * @throws IOException
	 */
	public static String readString(InputStream in, String encoding, boolean closeIn) throws IOException
	{
		Reader reader = getReader(in, encoding);

		return readString(reader, closeIn);
	}

	/**
	 * 从输入流读字符串。
	 * 
	 * @param in
	 * @param closeIn
	 * @return
	 * @throws IOException
	 */
	public static String readString(Reader in, boolean closeIn) throws IOException
	{
		StringWriter out = new StringWriter();

		try
		{
			write(in, out);
		}
		finally
		{
			if (closeIn)
				close(in);

			close(out);
		}

		return out.toString();
	}

	/**
	 * 从输入流读字节数组。
	 * 
	 * @param in
	 * @param closeIn
	 * @return
	 * @throws IOException
	 */
	public static byte[] readBytes(InputStream in, boolean closeIn) throws IOException
	{
		ByteArrayOutputStream out = null;

		try
		{
			out = new ByteArrayOutputStream();

			write(in, out);
		}
		finally
		{
			if (closeIn)
				close(in);

			close(out);
		}

		return out.toByteArray();
	}

	/**
	 * 读取字符输入流，并写入字符输出流。
	 * 
	 * @param reader
	 * @param writer
	 * @throws IOException
	 */
	public static void write(Reader reader, Writer writer) throws IOException
	{
		char[] cache = new char[512];
		int readLen = -1;

		while ((readLen = reader.read(cache)) > -1)
			writer.write(cache, 0, readLen);
	}

	/**
	 * 读取输入流，并写入输出流。
	 * 
	 * @param in
	 * @param out
	 * @throws IOException
	 */
	public static void write(InputStream in, OutputStream out) throws IOException {
		byte[] cache = new byte[1024];
		int readLen = -1;

		while ((readLen = in.read(cache)) > -1)
			out.write(cache, 0, readLen);
	}

	/**
	 * 将文件写入输出流。
	 * 
	 * @param file
	 * @param out
	 * @throws IOException
	 */
	public static void write(File file, OutputStream out) throws IOException {
		InputStream in = null;

		try {
			in = getInputStream(file);

			write(in, out);
		} finally {
			close(in);
		}
	}

	/**
	 * 将输入流写入文件。
	 * 
	 * @param in
	 * @param file
	 * @throws IOException
	 */
	public static void write(InputStream in, File file) throws IOException
	{
		OutputStream out = null;

		try
		{
			out = getOutputStream(file);

			write(in, out);
		}
		finally
		{
			close(out);
		}
	}

	/**
	 * 将文件写入ZIP输出流。
	 * 
	 * @param out
	 * @param file
	 * @param zipEntryName
	 *            文件的ZIP条目名，可以为{@code null}或者空字符串。
	 * @throws IOException
	 */
	public static void writeFileToZipOutputStream(ZipOutputStream out, File file, String zipEntryName)
			throws IOException
	{
		if (!file.exists())
			return;

		boolean isDirectory = file.isDirectory();
		boolean isZipEntryNameEmpty = (zipEntryName == null || zipEntryName.isEmpty());

		if (isDirectory)
		{
			if (isZipEntryNameEmpty) {
				zipEntryName = "";
			}
			else if (!zipEntryName.endsWith("/")) {
				zipEntryName = zipEntryName + "/";
			}
		}
		else if (isZipEntryNameEmpty)
		{
			zipEntryName = file.getName();
			isZipEntryNameEmpty = false;
		}

		if (!isZipEntryNameEmpty)
		{
			ZipEntry zipEntry = new ZipEntry(zipEntryName);
			out.putNextEntry(zipEntry);
		}

		if (!isDirectory)
		{
			InputStream fileIn = null;

			try
			{
				fileIn = new FileInputStream(file);
				write(fileIn, out);
			}
			finally
			{
				close(fileIn);
			}
		}

		if (!isZipEntryNameEmpty)
			out.closeEntry();

		if (isDirectory)
		{
			File[] children = file.listFiles();

			for (File child : children)
			{
				String myName = zipEntryName + child.getName();
				writeFileToZipOutputStream(out, child, myName);
			}
		}
	}

	/**
	 * 获取输入流的{@linkplain ByteArrayInputStream}输入流。
	 * 
	 * @param in
	 * @return
	 * @throws IOException
	 */
	public static ByteArrayInputStream getByteArrayInputStream(InputStream in) throws IOException
	{
		byte[] bytes = getBytes(in);

		return new ByteArrayInputStream(bytes);
	}

	/**
	 * 获取输入流的数据字节数组。
	 * 
	 * @param in
	 * @return
	 * @throws IOException
	 */
	public static byte[] getBytes(InputStream in) throws IOException
	{
		return getBytes(in, false);
	}

	/**
	 * 获取输入流的数据字节数组。
	 * 
	 * @param in
	 * @param closeIn
	 * @return
	 * @throws IOException
	 */
	public static byte[] getBytes(InputStream in, boolean closeIn) throws IOException
	{
		ByteArrayOutputStream out = new ByteArrayOutputStream();

		try
		{
			write(in, out);
			return out.toByteArray();
		}
		finally
		{
			if (closeIn)
				close(in);

			close(out);
		}
	}

	/**
	 * 获取输入流。
	 * 
	 * @param file
	 * @param encoding
	 *            允许为{@code null}
	 * @return
	 * @throws FileNotFoundException
	 * @throws UnsupportedEncodingException
	 */
	public static BufferedReader getReader(File file, String encoding)
			throws FileNotFoundException, UnsupportedEncodingException
	{
		return getReader(getInputStream(file), encoding);
	}

	/**
	 * 获取输入流。
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 * @throws UnsupportedEncodingException
	 */
	public static BufferedReader getReader(File file) throws FileNotFoundException, UnsupportedEncodingException
	{
		return getReader(getInputStream(file), (String) null);
	}

	/**
	 * 获取输入流。
	 * 
	 * @param in
	 * @param charset
	 *            允许为{@code null}
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	public static BufferedReader getReader(InputStream in, String charset) throws UnsupportedEncodingException
	{
		if (StringUtil.isEmpty(charset))
			return new BufferedReader(new InputStreamReader(in));
		else
			return new BufferedReader(new InputStreamReader(in, charset));
	}

	/**
	 * 获取输入流。
	 * 
	 * @param in
	 * @param charset
	 *            允许为{@code null}
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	public static BufferedReader getReader(InputStream in, Charset charset) throws UnsupportedEncodingException
	{
		if (charset == null)
			return new BufferedReader(new InputStreamReader(in));
		else
			return new BufferedReader(new InputStreamReader(in, charset));
	}

	/**
	 * 获取输入流。
	 * 
	 * @param s
	 * @return
	 */
	public static StringReader getReader(String s)
	{
		return new StringReader(s);
	}

	/**
	 * 获取{@linkplain BufferedReader}。
	 * 
	 * @param reader
	 * @return
	 */
	public static BufferedReader getBufferedReader(Reader reader)
	{
		return (reader instanceof BufferedReader ? (BufferedReader) reader : new BufferedReader(reader));
	}

	/**
	 * 获取输出流。
	 * 
	 * @param file
	 * @param encoding
	 * @return
	 * @throws FileNotFoundException
	 * @throws UnsupportedEncodingException
	 */
	public static BufferedWriter getWriter(File file, String encoding)
			throws FileNotFoundException, UnsupportedEncodingException
	{
		return getWriter(getOutputStream(file), encoding);
	}

	/**
	 * 获取输出流。
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 * @throws UnsupportedEncodingException
	 */
	public static BufferedWriter getWriter(File file) throws FileNotFoundException, UnsupportedEncodingException
	{
		return getWriter(getOutputStream(file), Charset.defaultCharset().name());
	}

	/**
	 * 获取输出流。
	 * 
	 * @param out
	 * @param encoding
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	public static BufferedWriter getWriter(OutputStream out, String encoding) throws UnsupportedEncodingException
	{
		return new BufferedWriter(new OutputStreamWriter(out, encoding));
	}

	/**
	 * 获取{@linkplain BufferedWriter}。
	 * 
	 * @param writer
	 * @return
	 */
	public static BufferedWriter getBufferedWriter(Writer writer)
	{
		return (writer instanceof BufferedWriter ? (BufferedWriter) writer : new BufferedWriter(writer));
	}

	/**
	 * 获取文件输入流。
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static InputStream getInputStream(File file) throws FileNotFoundException
	{
		return new FileInputStream(file);
	}

	/**
	 * 获取文件输入流。
	 *
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static InputStream getInputStream(String file) throws FileNotFoundException
	{
		return new FileInputStream(getFile(file));
	}

	/**
	 * 获取{@linkplain BufferedInputStream}。
	 * 
	 * @param in
	 * @return
	 */
	public static BufferedInputStream getBufferedInputStream(InputStream in)
	{
		return (in instanceof BufferedInputStream ? (BufferedInputStream) in : new BufferedInputStream(in));
	}

	/**
	 * 获取文件输出流。
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static OutputStream getOutputStream(File file) throws FileNotFoundException
	{
		return new FileOutputStream(file);
	}

	/**
	 * 获取文件输出流。
	 *
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static OutputStream getOutputStream(String file) throws FileNotFoundException
	{
		return new FileOutputStream(getFile(file));
	}

	/**
	 * 获取{@linkplain BufferedOutputStream}。
	 * 
	 * @param out
	 * @return
	 */
	public static BufferedOutputStream getBufferedOutputStream(OutputStream out)
	{
		return (out instanceof BufferedOutputStream ? (BufferedOutputStream) out : new BufferedOutputStream(out));
	}

	/**
	 * 获取ZIP输入流。
	 * <p>
	 * ZIP内的文件名将使用{@code UTF-8}编码。
	 * </p>
	 * 
	 * @param in
	 * @return
	 */
	public static ZipInputStream getZipInputStream(InputStream in)
	{
		return getZipInputStream(in, CHARSET_UTF_8);
	}

	/**
	 * 获取ZIP输入流。
	 * 
	 * @param in
	 * @param charset 允许为{@code null}、{@code ""}
	 * @return
	 */
	public static ZipInputStream getZipInputStream(InputStream in, String charset)
	{
		if (StringUtil.isEmpty(charset))
			charset = CHARSET_UTF_8;

		return getZipInputStream(in, Charset.forName(charset));
	}

	/**
	 * 获取ZIP输入流。
	 * 
	 * @param in
	 * @param charset 允许为{@code null}
	 * @return
	 */
	public static ZipInputStream getZipInputStream(InputStream in, Charset charset)
	{
		if (charset == null)
			charset = Charset.forName(CHARSET_UTF_8);

		ZipInputStream zin = new ZipInputStream(in, charset);

		return zin;
	}

	/**
	 * 获取ZIP输入流。
	 * <p>
	 * ZIP内的文件名将使用{@code UTF-8}编码。
	 * </p>
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipInputStream getZipInputStream(File file) throws FileNotFoundException
	{
		return getZipInputStream(getInputStream(file));
	}

	/**
	 * 获取ZIP输入流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}、{@code ""}
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipInputStream getZipInputStream(File file, String charset) throws FileNotFoundException
	{
		return getZipInputStream(getInputStream(file), charset);
	}

	/**
	 * 获取ZIP输入流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipInputStream getZipInputStream(File file, Charset charset) throws FileNotFoundException
	{
		return getZipInputStream(getInputStream(file), charset);
	}

	/**
	 * 获取ZIP输入流。
	 * <p>
	 * ZIP内的文件名将使用{@code UTF-8}编码。
	 * </p>
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipInputStream getZipInputStream(String file) throws FileNotFoundException
	{
		return getZipInputStream(getInputStream(file));
	}

	/**
	 * 获取ZIP输入流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}、{@code ""}
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipInputStream getZipInputStream(String file, String charset) throws FileNotFoundException
	{
		return getZipInputStream(getInputStream(file), charset);
	}

	/**
	 * 获取ZIP输入流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipInputStream getZipInputStream(String file, Charset charset) throws FileNotFoundException
	{
		return getZipInputStream(getInputStream(file), charset);
	}

	/**
	 * 获取ZIP输出流。
	 * <p>
	 * ZIP内的文件名将使用{@code UTF-8}编码。
	 * </p>
	 * 
	 * @param out
	 * @return
	 */
	public static ZipOutputStream getZipOutputStream(OutputStream out)
	{
		return getZipOutputStream(out, CHARSET_UTF_8);
	}

	/**
	 * 获取ZIP输出流。
	 * 
	 * @param out
	 * @param charset 允许为{@code null}、{@code ""}
	 * @return
	 */
	public static ZipOutputStream getZipOutputStream(OutputStream out, String charset)
	{
		if (StringUtil.isEmpty(charset))
			charset = CHARSET_UTF_8;

		return getZipOutputStream(out, Charset.forName(charset));
	}

	/**
	 * 获取ZIP输出流。
	 * 
	 * @param out
	 * @param charset 允许为{@code null}
	 * @return
	 */
	public static ZipOutputStream getZipOutputStream(OutputStream out, Charset charset)
	{
		if (charset == null)
			charset = Charset.forName(CHARSET_UTF_8);

		return new ZipOutputStream(out, charset);
	}

	/**
	 * 获取ZIP输出流。
	 * <p>
	 * ZIP内的文件名将使用{@code UTF-8}编码。
	 * </p>
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipOutputStream getZipOutputStream(File file) throws FileNotFoundException
	{
		return getZipOutputStream(getOutputStream(file));
	}

	/**
	 * 获取ZIP输出流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}、{@code ""}
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipOutputStream getZipOutputStream(File file, String charset) throws FileNotFoundException
	{
		return getZipOutputStream(getOutputStream(file), charset);
	}

	/**
	 * 获取ZIP输出流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipOutputStream getZipOutputStream(File file, Charset charset) throws FileNotFoundException
	{
		return getZipOutputStream(getOutputStream(file), charset);
	}

	/**
	 * 获取ZIP输出流。
	 * <p>
	 * ZIP内的文件名将使用{@code UTF-8}编码。
	 * </p>
	 * 
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipOutputStream getZipOutputStream(String file) throws FileNotFoundException
	{
		ZipOutputStream out = new ZipOutputStream(getOutputStream(file));

		return out;
	}

	/**
	 * 获取ZIP输出流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}、{@code ""}
	 * @par
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipOutputStream getZipOutputStream(String file, String charset) throws FileNotFoundException
	{
		return getZipOutputStream(getOutputStream(file), charset);
	}

	/**
	 * 获取ZIP输出流。
	 * 
	 * @param file
	 * @param charset 允许为{@code null}
	 * @par
	 * @return
	 * @throws FileNotFoundException
	 */
	public static ZipOutputStream getZipOutputStream(String file, Charset charset) throws FileNotFoundException
	{
		return getZipOutputStream(getOutputStream(file), charset);
	}

	/**
	 * 解压ZIP输入流至指定文件夹。
	 *
	 * @param zipInputStream
	 * @param directory
	 * @throws IOException
	 */
	public static void unzip(ZipInputStream zipInputStream, File directory) throws IOException
	{
		if (!directory.exists())
			directory.mkdirs();

		ZipEntry zipEntry = null;

		while ((zipEntry = zipInputStream.getNextEntry()) != null)
		{
			File my = getFile(directory, zipEntry.getName());

			if (zipEntry.isDirectory())
			{
				if (!my.exists())
					my.mkdirs();
			}
			else
			{
				File parent = my.getParentFile();

				if (parent != null && !parent.exists())
					parent.mkdirs();

				OutputStream out = getOutputStream(my);

				try
				{
					write(zipInputStream, out);
				}
				finally
				{
					close(out);
				}
			}

			zipInputStream.closeEntry();
		}
	}

	/**
	 * 拷贝文件。
	 *
	 * @param src
	 * @param dest
	 * @param srcAsSubDirectory
	 * @throws IOException
	 */
	public static void copy(File src, File dest, boolean srcAsSubDirectory) throws IOException
	{
		if (src.isDirectory())
		{
			if (!dest.exists())
				dest.mkdirs();
			else if (!dest.isDirectory())
				throw new IllegalArgumentException("[dest] must be directory");

			File targetDirectory = dest;
			if (srcAsSubDirectory)
				targetDirectory = getDirectory(dest, src.getName());

			File[] children = src.listFiles();
			if (children != null)
			{
				for (File child : children)
					copy(child, getFile(targetDirectory, child.getName()), false);
			}
		}
		else
		{
			if (dest.isDirectory())
			{
				File destFile = getFile(dest, src.getName());
				copy(src, destFile, false);
			}
			else
			{
				OutputStream out = null;

				try
				{
					out = IOUtil.getOutputStream(dest);
					IOUtil.write(src, out);
				}
				finally
				{
					IOUtil.close(out);
				}
			}
		}
	}

	/**
	 * 关闭{@linkplain AutoCloseable}。
	 * <p>
	 * 此方法不会抛出任何{@linkplain Throwable}。
	 * </p>
	 * 
	 * @param closeable
	 */
	public static void close(AutoCloseable closeable)
	{
		if (closeable == null)
			return;

		try
		{
			closeable.close();
		}
		catch (Throwable t)
		{
		}
	}

	/**
	 * 刷新{@linkplain Flushable}。
	 * 
	 * @param flushable
	 */
	public static void flush(Flushable flushable)
	{
		if (flushable == null)
			return;

		try
		{
			flushable.flush();
		}
		catch (IOException e)
		{
		}
	}

	/**
	 * 如果是{@linkplain AutoCloseable}，则将其关闭。
	 * <p>
	 * 此方法不会抛出异常。
	 * </p>
	 * 
	 * @param list
	 */
	public static void closeIf(List<?> list)
	{
		if (list == null)
			return;

		for (Object o : list)
			closeIf(o);
	}

	/**
	 * 如果是{@linkplain AutoCloseable}，则将其关闭。
	 * <p>
	 * 此方法不会抛出异常。
	 * </p>
	 * 
	 * @param objs
	 */
	public static void closeIf(Object[] objs)
	{
		if (objs == null)
			return;

		for (Object o : objs)
			closeIf(o);
	}

	/**
	 * 如果是{@linkplain AutoCloseable}，则将其关闭。
	 * <p>
	 * 此方法不会抛出异常。
	 * </p>
	 * 
	 * @param o
	 * @return
	 */
	public static boolean closeIf(Object o)
	{
		if (o instanceof AutoCloseable)
		{
			close((AutoCloseable) o);
			return true;
		}

		return false;
	}


	/**
	 * 获取子孙文件相对于祖先文件的路径。
	 * <p>
	 * 相对路径不会以{@linkplain #PATH_SEPARATOR}开头。
	 * </p>
	 *
	 * @param ancestor
	 * @param descendent
	 * @return
	 */
	public static String getRelativePath(File ancestor, File descendent)
	{
		String ap = ancestor.getAbsolutePath();
		String dp = descendent.getAbsolutePath();

		int index = dp.indexOf(ap);

		if (index != 0)
			throw new IllegalArgumentException(
					"File [" + descendent + "] is not descendent of File [" + ancestor + "]");

		String rp = dp.substring(index + ap.length());

		if (rp.startsWith(PATH_SEPARATOR))
			rp = rp.substring(PATH_SEPARATOR.length());

		return rp;
	}

	/**
	 * 获取文件对象。
	 *
	 * @param file
	 * @return
	 */
	public static File getFile(String file)
	{
		return getFileNullable(null, file, false);
	}

	/**
	 * 获取文件对象。
	 *
	 * @param file
	 * @param createDirectory
	 *            是否创建自身目录和上级目录
	 * @return
	 */
	public static File getFile(String file, boolean createDirectory)
	{
		return getFileNullable(null, file, createDirectory);
	}

	/**
	 * 获取指定目录下的文件对象。
	 *
	 * @param parent
	 * @param file
	 * @return
	 */
	public static File getFile(File parent, String file)
	{
		return getFile(parent, file, false);
	}

	/**
	 * 获取指定目录下的文件对象。
	 *
	 * @param parent
	 * @param file
	 * @param createDirectory
	 *            是否创建自身目录和上级目录
	 * @return
	 */
	public static File getFile(File parent, String file, boolean createDirectory)
	{
		if (parent == null)
			throw new IllegalArgumentException("[parent] must not be null");

		return getFileNullable(parent, file, createDirectory);
	}

	/**
	 * 获取目录对象。
	 * <p>
	 * 如果目录不存在，此方法会自动创建。
	 * </p>
	 *
	 * @param file
	 * @return
	 */
	public static File getDirectory(String file)
	{
		return getDirectory(file, true);
	}

	/**
	 * 获取目录对象。
	 *
	 * @param file
	 * @param create
	 *            是否自动创建
	 * @return
	 */
	public static File getDirectory(String file, boolean create)
	{
		return getDirectoryNullable(null, file, create);
	}

	/**
	 * 获取指定目录下的子目录。
	 * <p>
	 * 如果目录不存在，此方法会自动创建。
	 * </p>
	 *
	 * @param parent
	 * @param file
	 * @return
	 */
	public static File getDirectory(File parent, String file)
	{
		return getDirectory(parent, file, true);
	}

	/**
	 * 获取指定目录下的子目录。
	 *
	 * @param parent
	 * @param file
	 * @param create
	 *            是否自动创建
	 * @return
	 */
	public static File getDirectory(File parent, String file, boolean create)
	{
		if (parent == null)
			throw new IllegalArgumentException("[parent] must not be null");

		return getDirectoryNullable(parent, file, create);
	}

	/**
	 * 获取指定目录下的子目录。
	 *
	 * @param parent
	 *            允许为{@code null}
	 * @param file
	 * @param create
	 *            是否自动创建
	 * @return
	 */
	protected static File getDirectoryNullable(File parent, String file, boolean create)
	{
		file = trimPath(file);

		if (!file.endsWith(PATH_SEPARATOR))
			file += PATH_SEPARATOR;

		return getFileNullable(parent, file, create);
	}

	/**
	 * 获取文件对象。
	 *
	 * @param parent
	 *            允许为{@code null}
	 * @param file
	 *            文件，以{@code '/'}或者{@code '\'}结尾将被认为是目录
	 * @param createDirectory
	 *            是否创建自身目录和上级目录
	 * @return
	 */
	protected static File getFileNullable(File parent, String file, boolean createDirectory)
	{
		if (StringUtil.isEmpty(file))
			throw new IllegalArgumentException("[file] must not be empty");

		file = trimPath(file);

		// 只有限定了父级目录，才需要校验
		if (parent != null)
			checkBackwardPathNoTrim(file);

		File reFile = (parent == null ? new File(file) : new File(parent, file));

		if (createDirectory)
		{
			File reParent = reFile.getParentFile();

			if (reParent != null && !reParent.exists())
				reParent.mkdirs();

			if (file.endsWith(PATH_SEPARATOR) && !reFile.exists())
				reFile.mkdir();
		}

		return reFile;
	}

	/**
	 * 删除文件。
	 *
	 * @param file
	 * @return
	 */
	public static boolean deleteFile(File file)
	{
		if (!file.exists())
			return true;

		if (file.isDirectory())
		{
			File[] children = file.listFiles();

			for (File child : children)
				deleteFile(child);
		}

		return file.delete();
	}

	/**
	 * 清空目录，保留目录本身。
	 *
	 * @param directory
	 * @return
	 */
	public static boolean clearDirectory(File directory)
	{
		if (!directory.exists())
			return true;

		boolean clear = true;

		if (directory.isDirectory())
		{
			File[] children = directory.listFiles();

			for (File child : children)
			{
				boolean deleted = deleteFile(child);

				if (!deleted && clear)
					clear = false;
			}
		}

		return clear;
	}

	/**
	 * 在指定目录下生成一个文件。
	 *
	 * @param parent
	 * @return
	 */
	public static File generateUniqueFile(File parent)
	{
		return new File(parent, IdUtil.fastSimpleUUID());
	}

	/**
	 * 在指定目录下生成一个文件。
	 *
	 * @param parent
	 * @param extension
	 *            为{@code null}时不生成后缀
	 * @return
	 */
	public static File generateUniqueFile(File parent, String extension)
	{
		checkBackwardPath(extension);

		String name = (StringUtil.isEmpty(extension) ? IdUtil.fastSimpleUUID() : IdUtil.fastSimpleUUID() + "." + extension);
		return new File(parent, name);
	}

	/**
	 * 在指定目录下生成一个子文件夹。
	 *
	 * @param parent
	 * @return
	 */
	public static File generateUniqueDirectory(File parent)
	{
		File file = new File(parent, IdUtil.fastSimpleUUID());

		if (!file.exists())
			file.mkdirs();

		return file;
	}

	/**
	 * 列出指定目录下的文件名称。
	 *
	 * @param directory
	 * @return
	 */
	public static String[] listFileNames(File directory)
	{
		if (!directory.exists())
			return new String[0];

		return directory.list();
	}

	/**
	 * 获取{@linkplain File}的{@linkplain URL}。
	 *
	 * @param file
	 * @return
	 * @throws IllegalArgumentException
	 */
	public static URL toURL(File file) throws IllegalArgumentException
	{
		try
		{
			return file.toURI().toURL();
		}
		catch (MalformedURLException e)
		{
			throw new IllegalArgumentException("Illegal [" + file.toString() + "] to URL");
		}
	}

	/**
	 * 获取文件名后缀。
	 * <p>
	 * 如果文件名没有后缀，将返回{@code null}
	 * </p>
	 *
	 * @param file
	 * @return
	 */
	public static String getExtension(File file)
	{
		if (file.isDirectory())
			throw new IllegalArgumentException("[file] must not be directory");

		String name = file.getName();

		return getExtension(name);
	}

	/**
	 * 获取文件名后缀。
	 * <p>
	 * 如果文件名没有后缀，将返回{@code null}
	 * </p>
	 *
	 * @param fileName
	 * @return
	 */
	public static String getExtension(String fileName)
	{
		if (fileName == null)
			return null;

		int dotIdx = fileName.lastIndexOf('.');

		if (dotIdx > 0 && dotIdx < fileName.length() - 1)
			return fileName.substring(dotIdx + 1);
		else
			return null;
	}

	/**
	 * 是否为指定后缀的文件名。
	 *
	 * @param fileName
	 * @param extension
	 *            扩展名，可以带“.”前缀，也可不带
	 * @return
	 */
	public static boolean isExtension(String fileName, String extension)
	{
		if (StringUtil.isEmpty(fileName))
			return false;

		if (!extension.startsWith("."))
			extension = "." + extension;

		return fileName.toLowerCase().endsWith(extension.toLowerCase());
	}

	/**
	 * 是否为指定后缀的文件名。
	 *
	 * @param file
	 * @param extension
	 *            扩展名，可以带“.”前缀，也可不带
	 * @return
	 */
	public static boolean isExtension(File file, String extension)
	{
		return isExtension(file.getName(), extension);
	}

	/**
	 * 删除文件名后缀。
	 *
	 * @param fileName
	 * @return
	 */
	public static String deleteExtension(String fileName)
	{
		if (StringUtil.isEmpty(fileName))
			return fileName;

		int idx = fileName.lastIndexOf('.');

		if (idx < 0)
			return fileName;

		return fileName.substring(0, idx);
	}

	/**
	 * 连接路径。
	 *
	 * @param parent
	 * @param child
	 * @return
	 */
	public static String concatPath(String parent, String child)
	{
		return concatPath(parent, child, PATH_SEPARATOR);
	}

	/**
	 * 连接路径。
	 *
	 * @param parent
	 * @param child
	 * @param separator
	 * @return
	 */
	public static String concatPath(String parent, String child, String separator)
	{
		return concatPath(parent, child, separator, true);
	}

	/**
	 * 连接路径。
	 *
	 * @param parent
	 * @param child
	 * @param separator
	 * @param checkBackwardPath
	 * @return
	 */
	public static String concatPath(String parent, String child, String separator, boolean checkBackwardPath)
	{
		if (checkBackwardPath)
		{
			checkBackwardPath(parent);
			checkBackwardPath(child);
		}

		parent = trimPath(parent, separator);
		child = trimPath(child, separator);

		boolean parentEndsWith = parent.endsWith(separator);
		boolean childStartsWith = child.startsWith(separator);

		if (parentEndsWith && childStartsWith)
			return parent + child.substring(separator.length());
		else if (parentEndsWith || childStartsWith)
			return parent + child;
		else
			return parent + separator + child;
	}

	/**
	 * 整理路径。
	 * <p>
	 * 此方法将路径中的{@code "/"}、{@code "\"}统一替换为指定的{@linkplain #PATH_SEPARATOR}。
	 * </p>
	 *
	 * @param path
	 * @return
	 */
	public static String trimPath(String path)
	{
		return trimPath(path, PATH_SEPARATOR);
	}

	/**
	 * 整理路径。
	 * <p>
	 * 此方法将路径中的{@code "/"}、{@code "\"}统一替换为指定的{@code separator}。
	 * </p>
	 *
	 * @param path
	 * @param separator
	 * @return
	 */
	public static String trimPath(String path, String separator)
	{
		if (path == null)
			return null;

		if (separator.equals("\\"))
			return path.replace("/", separator);
		else
			return path.replace("\\", separator);
	}

	/**
	 * 删除开头的路径分隔符。
	 *
	 * @param path
	 * @return
	 */
	public static String deletePathSeparatorHead(String path)
	{
		return deletePathSeparatorHead(path, PATH_SEPARATOR);
	}

	/**
	 * 删除开头的路径分隔符。
	 *
	 * @param path
	 * @param separator
	 * @return
	 */
	public static String deletePathSeparatorHead(String path, String separator)
	{
		if (path == null)
			return null;

		if (path.indexOf(separator) == 0)
			path = path.substring(separator.length());

		return path;
	}

	/**
	 * 是否包含上行路径（{@code ../}、{@code ..\}）。
	 *
	 * @param path
	 * @return
	 */
	public static boolean containsBackwardPath(String path)
	{
		if (path == null)
			return false;

		return containsBackwardPathNoTrim(trimPath(path));
	}

	protected static boolean containsBackwardPathNoTrim(String path)
	{
		if (path == null)
			return false;

		return (path.indexOf(".." + PATH_SEPARATOR) > -1 || path.indexOf(PATH_SEPARATOR + "..") > -1);
	}

	/**
	 * 确保{@code path}中不包含上行路径。
	 *
	 * @param path
	 * @throws IllegalArgumentException
	 */
	public static void checkBackwardPath(String path) throws IllegalArgumentException
	{
		if (path == null)
			return;

		checkBackwardPathNoTrim(trimPath(path));
	}

	protected static void checkBackwardPathNoTrim(String path) throws IllegalArgumentException
	{
		if (containsBackwardPathNoTrim(path))
			throw new IllegalArgumentException("[../] and [..\\] is not allowed in path [" + path + "]");
	}

	/**
	 * 创建临时文件夹。
	 *
	 * @return
	 * @throws IOException
	 */
	public static File createTempDirectory() throws IOException
	{
		String prefix = "IKAS_TMP_FILE";

		File tmp = File.createTempFile(prefix, null);

		if (!tmp.delete())
			throw new IOException("Could not create temp directory for prefix '" + prefix + "'");

		if (!tmp.mkdir())
			throw new IOException("Could not create temp directory for prefix '" + prefix + "'");

		return tmp;
	}

	/**
	 * 创建临时文件。
	 *
	 * @return
	 * @throws IOException
	 */
	public static File createTempFile() throws IOException
	{
		String prefix = "IKAS_TMP_FILE";
		return File.createTempFile(prefix, null);
	}

	/**
	 * 创建临时文件。
	 *
	 * @param extension
	 * @return
	 * @throws IOException
	 */
	public static File createTempFile(String extension) throws IOException
	{
		String prefix = "IKAS_TMP_FILE";
		return File.createTempFile(prefix, extension);
	}

    /**
     * 判断文件的编码格式
     *
     * @param filePath
     * @return 文件编码格式
     * @throws Exception
     */
    @SneakyThrows
    public static String codeString(String filePath) {
        BufferedInputStream bin = new BufferedInputStream(getInputStream(filePath));
        int p = (bin.read() << 8) + bin.read();
        String code = null;
        switch (p) {
            case 0xefbb:
                code = "UTF-8";
                break;
            case 0xfffe:
                code = "Unicode";
                break;
            case 0xfeff:
                code = "UTF-16BE";
                break;
            default:
                code = "GBK";
        }
        IOUtils.closeQuietly(bin);
        return code;
    }
}
