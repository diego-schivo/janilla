/*
 * MIT License
 *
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
package com.janilla.officialwebsite.frontend;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.janilla.frontend.ApiClient;
import com.janilla.frontend.Template;
import com.janilla.ioc.DiFactory;
import com.janilla.web.ResourceMap;
import com.janilla.websitetemplate.frontend.WebsiteIndexFactory;

class IndexFactoryImpl extends WebsiteIndexFactory<JanillaWebsiteFrontendConfig> {

	public IndexFactoryImpl(JanillaWebsiteFrontendConfig config, ResourceMap resourceMap, DiFactory diFactory,
			ApiClient apiClient) {
		super(config, resourceMap, diFactory, apiClient);
	}

	@Override
	public Template websiteTemplate(String name) {
		return template("website/" + name);
	}

	@Override
	protected Map<String, String> env() {
		var m = super.env();
		m.put("appResolution", config.appResolution().toString());
		return m;
	}

	@Override
	protected void putImports(Map<String, String> map) {
		super.putImports(map);

		Stream.of("app", "archive", "content", "footer", "header", "hero")
				.forEach(x -> map.put(x, config.basePath() + "/" + x + ".js"));
	}

	@Override
	protected String websiteImportKey(String name) {
		return "website/" + name;
	}

	@Override
	protected void addTemplates(List<Template> list) {
		super.addTemplates(list);

		Stream.of("app").map(this::template).forEach(list::add);
	}
}
