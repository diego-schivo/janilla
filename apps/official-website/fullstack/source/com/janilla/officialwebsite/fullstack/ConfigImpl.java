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
package com.janilla.officialwebsite.fullstack;

import java.util.Map;

import com.janilla.officialwebsite.AppResolution;
import com.janilla.officialwebsite.backend.JanillaWebsiteBackendConfig;
import com.janilla.officialwebsite.frontend.JanillaWebsiteFrontendConfig;
import com.janilla.websitetemplate.fullstack.WebsiteFullstackConfig;

record ConfigImpl(Api api, AppResolution appResolution, Map<String, ?> backends, Database database, Download download,
		Map<String, ?> frontends, HttpServer httpServer, Jwt jwt, String key, Boolean liveDemo, Mail mail,
		String basePath, String title, Upload upload)
		implements WebsiteFullstackConfig, JanillaWebsiteBackendConfig, JanillaWebsiteFrontendConfig {
}
