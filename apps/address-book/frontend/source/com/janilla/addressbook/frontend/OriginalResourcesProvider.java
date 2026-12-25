/*
 * MIT License
 *
 * Copyright (c) React Training LLC 2015-2019
 * Copyright (c) Remix Software Inc. 2020-2021
 * Copyright (c) Shopify Inc. 2022-2023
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
package com.janilla.addressbook.frontend;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.util.Map;

import com.janilla.addressbook.AddressBookDomain;
import com.janilla.blanktemplate.frontend.DownloadResourcesProvider;

class OriginalResourcesProvider extends DownloadResourcesProvider {

	OriginalResourcesProvider(AddressBookFrontendConfig config, AddressBookDomain domain) {
		super("https://raw.githubusercontent.com/remix-run/react-router/refs/heads/main/tutorials/address-book/public",
				config, domain);
	}

	@Override
	protected String fileName() {
		return "address-book-public.zip";
	}

	@Override
	protected void download() {
		try (var fs = FileSystems.newFileSystem(file(), Map.of("create", "true"))) {
			for (var s : new String[] { "/favicon.ico" }) {
				var f = fs.getPath(s);
				var d = f.getParent();
				if (!Files.exists(d))
					Files.createDirectories(d);
				domain.download(url + s, f);
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
