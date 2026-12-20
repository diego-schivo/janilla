/*
 * MIT License
 *
 * Copyright (c) 2010-2026 Google LLC. https://angular.dev/license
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
package com.janilla.homes.frontend;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.util.Map;

import com.janilla.blanktemplate.frontend.DownloadResourcesProvider;
import com.janilla.homes.HomesDomain;

class OriginalResourcesProvider extends DownloadResourcesProvider {

	OriginalResourcesProvider(HomesFrontendConfig config, HomesDomain domain) {
		super("https://raw.githubusercontent.com/angular/angular/refs/heads/main/adev/src/content/tutorials/first-app/steps/14-http/src-final",
				config, domain);
	}

	@Override
	protected String fileName() {
		return "homes.zip";
	}

	@Override
	protected void download() {
		try (var fs = FileSystems.newFileSystem(file(), Map.of("create", "true"))) {
			for (var s : new String[] { "/favicon.ico", "/public/location-pin.svg", "/public/logo.svg" }) {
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
