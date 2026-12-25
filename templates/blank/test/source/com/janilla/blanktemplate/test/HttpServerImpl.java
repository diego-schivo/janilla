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
package com.janilla.blanktemplate.test;

import java.net.SocketAddress;
import java.util.Map;

import javax.net.ssl.SSLContext;

import com.janilla.blanktemplate.fullstack.BlankFullstack;
import com.janilla.http.DefaultHttpServer;
import com.janilla.http.HttpExchange;
import com.janilla.http.HttpHandler;
import com.janilla.http.HttpRequest;
import com.janilla.http.HttpResponse;
import com.janilla.ioc.DiFactory;

class HttpServerImpl extends DefaultHttpServer {

	protected final BlankFullstack<?, ?> fullstack;

	public HttpServerImpl(SocketAddress endpoint, SSLContext sslContext, HttpHandler handler, DiFactory diFactory,
			BlankFullstack<?, ?> fullstack) {
		super(endpoint, sslContext, handler, diFactory);
		this.fullstack = fullstack;
	}

	@Override
	public HttpExchange createExchange(HttpRequest request, HttpResponse response) {
		if (WebHandling.TEST_ONGOING.get()) {
			var a = request.getPath().startsWith("/api/") ? fullstack.backend() : fullstack.frontend();
			return a.diFactory().newInstance(a.diFactory().classFor(HttpExchange.class),
					Map.of("request", request, "response", response));
		}
		return super.createExchange(request, response);
	}
}
