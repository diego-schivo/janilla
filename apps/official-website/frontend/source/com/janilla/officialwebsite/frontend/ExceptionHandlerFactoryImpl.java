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

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

import com.janilla.blanktemplate.frontend.BlankFrontendExceptionHandlerFactory;
import com.janilla.blanktemplate.frontend.BlankIndexFactory;
import com.janilla.http.HttpExchange;
import com.janilla.http.HttpHandlerFactory;
import com.janilla.http.HttpServer;
import com.janilla.ioc.DiFactory;
import com.janilla.net.Server;
import com.janilla.officialwebsite.JanillaWebsiteDomain;
import com.janilla.web.Error;
import com.janilla.web.RenderableFactory;
import com.janilla.web.WebAppConfig;

class ExceptionHandlerFactoryImpl extends BlankFrontendExceptionHandlerFactory {

	private static final Logger LOGGER = System.getLogger(ExceptionHandlerFactoryImpl.class.getName());

	private final JanillaWebsiteFrontend frontend;

	ExceptionHandlerFactoryImpl(WebAppConfig config, HttpHandlerFactory rootFactory, DiFactory diFactory,
			BlankIndexFactory<?> indexFactory, RenderableFactory renderableFactory, JanillaWebsiteFrontend frontend) {
		super(config, rootFactory, diFactory, indexFactory, renderableFactory);
		this.frontend = frontend;
	}

	@Override
	protected boolean handle(Error error, HttpExchange exchange) {
		if (error != null && error.code() == 404) {
			var f = frontend.frontend(exchange.request());
			LOGGER.log(Level.DEBUG, "f={0}", f);

			if (f != null) {
				var s = (HttpServer) Server.SCOPED.get();
				ScopedValue.where(JanillaWebsiteDomain.WEB_APP, f)
						.run(() -> s.exchange(exchange.request(), exchange.response()));
				return true;
			}
		}
		return super.handle(error, exchange);
	}
}
