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
package com.janilla.officialwebsite;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

import com.janilla.http.HttpRequest;
import com.janilla.java.Converter;
import com.janilla.java.Copier;
import com.janilla.web.WebApp;
import com.janilla.websitetemplate.WebsiteDomain;

public class JanillaWebsiteDomain extends WebsiteDomain {

	private static final Logger LOGGER = System.getLogger(JanillaWebsiteDomain.class.getName());

	public static final ScopedValue<WebApp<?, ?>> WEB_APP = ScopedValue.newInstance();

	protected final JanillaWebsiteConfig config;

	public JanillaWebsiteDomain(Converter converter, Copier copier, JanillaWebsiteConfig config) {
		super(converter, copier);
		this.config = config;
	}

	public boolean canHandle(HttpRequest request) {
		var ar = config.appResolution();
		var id = ar == AppResolution.BY_AUTHORITY ? ar.id(request) : null;
		LOGGER.log(Level.DEBUG, "ar={0}, id={1}", ar, id);
		return id == null;
	}
}
