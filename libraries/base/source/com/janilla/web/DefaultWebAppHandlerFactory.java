/*
 * Copyright (c) 2024, 2026, Diego Schivo. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Diego Schivo designates
 * this particular file as subject to the "Classpath" exception as
 * provided by Diego Schivo in the LICENSE file that accompanied this
 * code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Diego Schivo, diego.schivo@janilla.com or visit
 * www.janilla.com if you need additional information or have any questions.
 */
package com.janilla.web;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import com.janilla.http.HttpHandler;
import com.janilla.http.HttpHandlerFactory;
import com.janilla.ioc.DiFactory;
import com.janilla.java.Java;

public class DefaultWebAppHandlerFactory implements WebAppHandlerFactory {

	private static final Logger LOGGER = System.getLogger(DefaultWebAppHandlerFactory.class.getName());

	protected final DiFactory diFactory;

	protected final List<HttpHandlerFactory> handlerFactories;

	public DefaultWebAppHandlerFactory(DiFactory diFactory) {
		this.diFactory = diFactory;
		handlerFactories = buildFactories().stream().filter(x -> x != null).toList();
		LOGGER.log(Level.DEBUG, "handlerFactories={0}", handlerFactories);
	}

	@Override
	public HttpHandler newHandler(Object input) {
		for (var f : handlerFactories) {
			var h = f.newHandler(input);
			if (h != null) {
//					IO.println("ApplicationHandlerBuilder.createHandler, f=" + f + ", h=" + h);
				return h;
			}
		}
		return null;
	}

	protected List<HttpHandlerFactory> buildFactories() {
		return Java.arrayList(buildInvocationHandlerFactory(), buildTemplateHandlerFactory(), buildJsonHandlerFactory(),
				buildResourceHandlerFactory(), buildExceptionHandlerFactory());
	}

	protected HttpHandlerFactory buildExceptionHandlerFactory() {
		return Objects.requireNonNull(
				diFactory.newInstance(diFactory.classFor(ExceptionHandlerFactory.class), Map.of("rootFactory", this)));
	}

	protected HttpHandlerFactory buildInvocationHandlerFactory() {
		return Objects.requireNonNull(diFactory.newInstance(diFactory.classFor(InvocationHandlerFactory.class),
				Java.hashMap("instanceResolver", (Function<Class<?>, Object>) x -> {
					var y = diFactory.context();
//							IO.println("ApplicationHandlerFactory.buildMethodHandlerFactory, x=" + x + ", y=" + y);
					return x.isAssignableFrom(y.getClass()) ? diFactory.context()
							: diFactory.newInstance(diFactory.classFor(x));
				}, "rootFactory", this)));
	}

	protected HttpHandlerFactory buildJsonHandlerFactory() {
		return Objects.requireNonNull(
				diFactory.newInstance(diFactory.classFor(JsonHandlerFactory.class), Map.of("rootFactory", this)));
	}

	protected ResourceHandlerFactory buildResourceHandlerFactory() {
		return Objects.requireNonNull(
				diFactory.newInstance(diFactory.classFor(ResourceHandlerFactory.class), Map.of("rootFactory", this)));
	}

	protected HttpHandlerFactory buildTemplateHandlerFactory() {
		return Objects.requireNonNull(
				diFactory.newInstance(diFactory.classFor(TemplateHandlerFactory.class), Map.of("rootFactory", this)));
	}
}
