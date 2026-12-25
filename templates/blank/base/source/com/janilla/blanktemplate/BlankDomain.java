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
package com.janilla.blanktemplate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;

import javax.net.ssl.SSLContext;

import com.janilla.cms.CmsDomain;
import com.janilla.http.DefaultHttpClient;
import com.janilla.http.DefaultHttpRequest;
import com.janilla.java.Converter;
import com.janilla.java.Copier;

public class BlankDomain extends CmsDomain {

	public BlankDomain(Converter converter, Copier copier) {
		super(converter, copier);
	}

	public void download(String uri, Path file) {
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
				if (!Files.exists(file.getParent()))
					Files.createDirectories(file.getParent());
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
