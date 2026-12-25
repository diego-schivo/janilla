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
package com.janilla.ecommercetemplate.fullstack;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.janilla.ecommercetemplate.EcommerceDomain;
import com.janilla.ecommercetemplate.backend.EcommerceBackend;
import com.janilla.ecommercetemplate.frontend.EcommerceFrontend;
import com.janilla.ioc.DiFactory;
import com.janilla.ioc.Ioc;
import com.janilla.java.Java;
import com.janilla.web.WebApp;
import com.janilla.websitetemplate.fullstack.WebsiteFullstack;

public class EcommerceFullstack<C extends EcommerceFullstackConfig, D extends EcommerceDomain>
		extends WebsiteFullstack<C, D> {

	private static final Logger LOGGER = System.getLogger(EcommerceFullstack.class.getName());

	public static final Class<?>[] CONFIG_CLASSES = { EcommerceBackend.class, EcommerceFrontend.class,
			EcommerceFullstack.class };

	public static Stream<Class<?>> diTypes() {
		return Stream.of(WebsiteFullstack.diTypes(), Java.getPackageTypes("com.janilla.ecommercetemplate"),
				Java.getPackageTypes("com.janilla.ecommercetemplate.backend"),
				Java.getPackageTypes("com.janilla.ecommercetemplate.frontend"),
				Java.getPackageTypes("com.janilla.ecommercetemplate.fullstack")).flatMap(x -> x);
	};

	public static void main(String[] args) {
		LOGGER.log(Level.INFO, "pid={0}, path={1}", String.valueOf(ProcessHandle.current().pid()),
				Path.of("").toAbsolutePath());

		var a = new WebApp[1];
		var f = Ioc.diFactory(diTypes().toList(), () -> a[0], "fullstack");
		var c = newConfig(CONFIG_CLASSES, args.length != 0 ? args[0] : null, f);
		f.newInstance(f.classFor(WebApp.class), Java.hashMap("config", c, "diFactory", f, "context",
				(Consumer<Object>) (x -> a[0] = (WebApp<?, ?>) x)));
		serve(a[0]);
	}

	public EcommerceFullstack(C config, DiFactory diFactory, Consumer<Object> context) {
		this(config, diFactory, context, EcommerceBackend.class, EcommerceFrontend.class);
	}

	@SuppressWarnings("rawtypes")
	protected EcommerceFullstack(C config, DiFactory diFactory, Consumer<Object> context, Class backendClass,
			Class frontendClass) {
		super(config, diFactory, context, backendClass, frontendClass);
	}

	@Override
	protected Stream<Class<?>> diBackendTypes() {
		return Stream.of(diTypes(backendClass), Java.getPackageTypes("com.janilla.blanktemplate.fullstack"),
				Java.getPackageTypes("com.janilla.websitetemplate.fullstack"),
				Java.getPackageTypes("com.janilla.ecommercetemplate.fullstack")).flatMap(x -> x);
	}

	@Override
	protected Stream<Class<?>> diFrontendTypes() {
		return Stream.of(diTypes(frontendClass), Java.getPackageTypes("com.janilla.blanktemplate.fullstack"),
				Java.getPackageTypes("com.janilla.websitetemplate.fullstack"),
				Java.getPackageTypes("com.janilla.ecommercetemplate.fullstack")).flatMap(x -> x);
	}
}
