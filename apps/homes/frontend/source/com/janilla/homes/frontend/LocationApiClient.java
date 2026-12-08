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

import java.lang.reflect.Type;
import java.net.URI;

import com.janilla.frontend.web.FrontendConfig;
import com.janilla.homes.Location;
import com.janilla.http.DefaultHttpRequest;
import com.janilla.http.HttpClient;
import com.janilla.java.Converter;
import com.janilla.java.SimpleParameterizedType;
import com.janilla.persistence.ListPortion;

class LocationApiClient {

	protected final FrontendConfig config;

	protected final Converter converter;

	protected final HttpClient httpClient;

	public LocationApiClient(FrontendConfig config, HttpClient httpClient, Converter converter) {
		this.config = config;
		this.httpClient = httpClient;
		this.converter = converter;
	}

	public ListPortion<Location> read() {
		var u = URI.create(config.api().url() + "/locations");
		var o = httpClient.send(new DefaultHttpRequest("GET", u), HttpClient.JSON);
		return converter.convert(o, new SimpleParameterizedType(ListPortion.class, new Type[] { Location.class }));
	}

	public Location read(Long id) {
		var u = URI.create(config.api().url() + "/locations/" + id);
		var o = httpClient.send(new DefaultHttpRequest("GET", u), HttpClient.JSON);
		return converter.convert(o, Location.class);
	}

}
