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
package com.janilla.officialwebsite.backend;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.janilla.backend.web.Backend;
import com.janilla.http.HttpHandler;
import com.janilla.http.HttpRequest;
import com.janilla.ioc.DiFactory;
import com.janilla.ioc.Ioc;
import com.janilla.java.Java;
import com.janilla.officialwebsite.App;
import com.janilla.officialwebsite.JanillaWebsiteDomain;
import com.janilla.web.NotFoundException;
import com.janilla.web.WebApp;
import com.janilla.web.WebAppHandlerFactory;
import com.janilla.websitetemplate.backend.WebsiteBackend;

public class JanillaWebsiteBackend extends WebsiteBackend<JanillaWebsiteBackendConfig, JanillaWebsiteDomain> {

	private static final Logger LOGGER = System.getLogger(JanillaWebsiteBackend.class.getName());

	public static Stream<Class<?>> diTypes() {
		return Stream.of(WebsiteBackend.diTypes(), Java.getPackageTypes("com.janilla.officialwebsite"),
				Java.getPackageTypes("com.janilla.officialwebsite.backend")).flatMap(x -> x);
	};

	public static void main(String[] args) {
		LOGGER.log(Level.INFO, "pid={0}, path={1}", String.valueOf(ProcessHandle.current().pid()),
				Path.of("").toAbsolutePath());

		var a = new WebApp[1];
		var f = Ioc.diFactory(diTypes().toList(), () -> a[0]);
		var cfg = newConfig(new Class<?>[] { JanillaWebsiteBackend.class }, args.length != 0 ? args[0] : null, f);
		var ctx = (Consumer<Object>) (x -> a[0] = (WebApp<?, ?>) x);
		f.newInstance(f.classFor(WebApp.class), Java.hashMap("config", cfg, "diFactory", f, "context", ctx));
		serve(a[0]);
	}

	protected final Map<String, Backend<?, ?>> backends = new ConcurrentHashMap<>();

	public JanillaWebsiteBackend(JanillaWebsiteBackendConfig config, DiFactory diFactory, Consumer<Object> context) {
		super(config, diFactory, context, Data.class, SeedData.class);
	}

	public Backend<?, ?> backend(HttpRequest request) {
		var id = config.appResolution().id(request);
		return id != null && !id.isBlank() ? backends.computeIfAbsent(id, _ -> {
			var a = persistence.crud(App.class).read(id);
			LOGGER.log(Level.DEBUG, "a={0}", a);

			if (a == null)
				return null;
			try {
				var c = Class.forName(a.backend());
				LOGGER.log(Level.DEBUG, "c={0}", c);

				@SuppressWarnings("unchecked")
				var tt = ((Stream<Class<?>>) c.getDeclaredMethod("diTypes").invoke(null)).toList();
				var a2 = new WebApp[1];
				var dif = Ioc.diFactory(tt, () -> a2[0]);
				var cfg = newConfig(Stream.of(toConfigMap(c), (Map<?, ?>) config.backends().get(a.id()))
						.filter(x -> x != null).toArray(Map<?, ?>[]::new), dif);
				var ctx = (Consumer<Object>) x -> a2[0] = (WebApp<?, ?>) x;
				return (Backend<?, ?>) dif.newInstance(c,
						Java.hashMap("config", cfg, "diFactory", dif, "context", ctx));
			} catch (ReflectiveOperationException e) {
				throw new RuntimeException(e);
			}
		}) : null;
	}

	@Override
	protected HttpHandler newHttpHandler() {
		var hf = diFactory.newInstance(diFactory.classFor(WebAppHandlerFactory.class));
		return x -> {
			var b = (Backend<?, ?>) JanillaWebsiteDomain.WEB_APP.orElse(this);
			var h = b == this ? hf.newHandler(Objects.requireNonNullElse(x.exception(), x.request())) : b.httpHandler();
			if (h == null)
				throw new NotFoundException(
						x.request().getHeaderValue(":method") + " " + x.request().getHeaderValue(":path"));
			return ScopedValue.where(SCOPED, b).call(() -> h.handle(x));
		};
	}
}
