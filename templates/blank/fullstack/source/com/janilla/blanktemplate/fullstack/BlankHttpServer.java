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
package com.janilla.blanktemplate.fullstack;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.SocketAddress;
import java.util.Map;

import javax.net.ssl.SSLContext;

import com.janilla.blanktemplate.backend.BlankBackend;
import com.janilla.blanktemplate.frontend.BlankFrontend;
import com.janilla.http.DefaultHttpServer;
import com.janilla.http.HttpExchange;
import com.janilla.http.HttpHandler;
import com.janilla.http.HttpRequest;
import com.janilla.http.HttpResponse;
import com.janilla.ioc.DiFactory;
import com.janilla.java.Scope;
import com.janilla.web.WebApp;

@Scope("fullstack")
public class BlankHttpServer extends DefaultHttpServer {

	private static final Logger LOGGER = System.getLogger(DefaultHttpServer.class.getName());

	protected final BlankBackend<?, ?> backend;

	protected final BlankFrontend<?, ?> frontend;

	public BlankHttpServer(SocketAddress endpoint, SSLContext sslContext, HttpHandler handler, DiFactory diFactory,
			BlankFrontend<?, ?> frontend, BlankBackend<?, ?> backend) {
		super(endpoint, sslContext, handler, diFactory);
		this.backend = backend;
		this.frontend = frontend;
	}

	@Override
	public HttpExchange createExchange(HttpRequest request, HttpResponse response) {
//		IO.println("BlankHttpServer.createExchange, request.getPath()=" + request.getPath());
		var wa = webApp(request);
		var x = wa.diFactory().newInstance(wa.diFactory().classFor(HttpExchange.class),
				Map.of("request", request, "response", response));
		return x != null ? x : super.createExchange(request, response);
	}

	protected WebApp<?, ?> webApp(HttpRequest request) {
		var p1 = request.getPath();
		var p2 = backend.config().basePath() + "/api/";
		var wa = p1.startsWith(p2) ? backend : frontend;
		LOGGER.log(Level.DEBUG, "p1={0}, p2={1}, wa={2}", p1, p2, wa);
		return wa;
	}
}
