/*
 * Copyright 2012-2025 the original author or authors.
 * Copyright 2024-2026 Diego Schivo
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.janilla.petclinic.frontend;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.util.Map;

import com.janilla.blanktemplate.frontend.DownloadResourcesProvider;
import com.janilla.petclinic.PetclinicDomain;

class StaticResourcesProvider extends DownloadResourcesProvider {

	StaticResourcesProvider(PetclinicFrontendConfig config, PetclinicDomain domain) {
		super("https://raw.githubusercontent.com/spring-projects/spring-petclinic/refs/heads/main/src/main/resources/static",
				config, domain);
	}

	@Override
	protected String fileName() {
		return "petclinic-static.zip";
	}

	@Override
	protected void download() {
		try (var fs = FileSystems.newFileSystem(file(), Map.of("create", "true"))) {
			for (var s : new String[] { "/resources/css/petclinic.css", "/resources/fonts/montserrat-webfont.eot",
					"/resources/fonts/montserrat-webfont.svg", "/resources/fonts/montserrat-webfont.ttf",
					"/resources/fonts/montserrat-webfont.woff", "/resources/fonts/varela_round-webfont.eot",
					"/resources/fonts/varela_round-webfont.svg", "/resources/fonts/varela_round-webfont.ttf",
					"/resources/fonts/varela_round-webfont.woff", "/resources/images/favicon.png",
					"/resources/images/pets.png", "/resources/images/spring-logo.svg",
					"/resources/images/spring-logo-dataflow.png",
					"/resources/images/spring-logo-dataflow-mobile.png" }) {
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
