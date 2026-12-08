/*
 * MIT License
 *
 * Copyright (c) 2018-2026 Payload CMS, LLC <info@payloadcms.com>
 * Copyright (c) 2024-2026 Diego Schivo
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.janilla.blanktemplate.frontend;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URI;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.net.ssl.SSLContext;

import com.janilla.http.DefaultHttpClient;
import com.janilla.http.DefaultHttpRequest;
import com.janilla.java.Java;
import com.janilla.web.FileResource;
import com.janilla.web.Resource;
import com.janilla.web.ResourcesProvider;
import com.janilla.web.ZipEntryResource;

public class DownloadResourcesProvider implements ResourcesProvider {

	private static final Logger LOGGER = System.getLogger(DownloadResourcesProvider.class.getName());

	protected final String url;

	protected final BlankFrontendConfig config;

	public DownloadResourcesProvider(String url, BlankFrontendConfig config) {
		this.url = url;
		this.config = config;
	}

	@Override
	public Map<String, Resource> getResources() {
		var f = file();
		if (!Files.exists(f))
			download();

		Resource r;
		try {
			r = new FileResource(f.toString(), Files.size(f));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		var fs = Java.zipFileSystem(URI.create("jar:" + r.uri()));
		try (var pp = Files.walk(fs.getPath("/"))) {
			return pp.filter(Files::isRegularFile).peek(x -> LOGGER.log(Level.DEBUG, "x={0}", x))
					.collect(Collectors.toMap(x -> x.toString(), x -> {
						try {
							return new ZipEntryResource(r, x.toString(), Files.size(x));
						} catch (IOException e) {
							throw new UncheckedIOException(e);
						}
					}, (_, x) -> x, LinkedHashMap::new));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public int hashCode() {
		return Objects.hash(url);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		var other = (DownloadResourcesProvider) obj;
		return Objects.equals(url, other.url);
	}

	protected Path file() {
		Path d;
		{
			var s = config.download().directory();
			if (s.startsWith("~"))
				s = System.getProperty("user.home") + s.substring(1);

			var p = Path.of(s);
			if (!Files.exists(p))
				try {
					Files.createDirectories(p);
				} catch (IOException e) {
					throw new UncheckedIOException(e);
				}
			d = p;
		}

		return d.resolve(fileName());
	}

	protected String fileName() {
		return url.substring(url.lastIndexOf('/') + 1);
	}

	protected void download() {
		download(url, file());
	}

	protected void download(String uri, Path file) {
		SSLContext c;
		try {
			c = SSLContext.getDefault();
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		}
		var rq = new DefaultHttpRequest("GET", URI.create(uri));
		var l = new DefaultHttpClient(c).send(rq, rs -> {
			if (rs.getHeaderValue(":status").equals("302"))
				return rs.getHeaderValue("location");

			try {
				Files.copy(Channels.newInputStream((ReadableByteChannel) rs.getBody()), file);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
			return null;
		});
		if (l != null)
			download(l, file);
	}
}
