/*
 * MIT License
 *
 * Copyright (c) 2024 Vercel, Inc.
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
package com.janilla.acmedashboard.frontend;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.util.Map;

import com.janilla.acmedashboard.AcmeDashboardDomain;
import com.janilla.blanktemplate.frontend.DownloadResourcesProvider;

class OriginalResourcesProvider extends DownloadResourcesProvider {

	OriginalResourcesProvider(AcmeDashboardFrontendConfig config, AcmeDashboardDomain domain) {
		super("https://raw.githubusercontent.com/vercel/next-learn/refs/heads/main/dashboard/final-example", config,
				domain);
	}

	@Override
	protected String fileName() {
		return "acme-dashboard.zip";
	}

	@Override
	protected void download() {
		try (var fs = FileSystems.newFileSystem(file(), Map.of("create", "true"))) {
			for (var s : new String[] { "/app/favicon.ico", "/public/customers/amy-burns.png",
					"/public/customers/balazs-orban.png", "/public/customers/delba-de-oliveira.png",
					"/public/customers/evil-rabbit.png", "/public/customers/lee-robinson.png",
					"/public/customers/michael-novotny.png", "/public/hero-desktop.png", "/public/hero-mobile.png" }) {
				var f = fs.getPath(s);
				var d = f.getParent();
				if (!Files.exists(d))
					Files.createDirectories(d);
				domain.download(url + s, f);
			}

			for (var s : new String[] { "arrow-left.svg", "arrow-path.svg", "arrow-right.svg", "at-symbol.svg",
					"banknotes.svg", "calendar.svg", "check.svg", "clock.svg", "currency-dollar.svg",
					"document-duplicate.svg", "globe-alt.svg", "home.svg", "inbox.svg", "key.svg",
					"magnifying-glass.svg", "pencil.svg", "plus.svg", "power.svg", "trash.svg", "user-circle.svg",
					"user-group.svg" }) {
				var f = fs.getPath("/public/icons/" + s);
				var d = f.getParent();
				if (!Files.exists(d))
					Files.createDirectories(d);
				domain.download(
						"https://raw.githubusercontent.com/tailwindlabs/heroicons/refs/heads/master/optimized/24/outline/"
								+ s,
						f);
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
