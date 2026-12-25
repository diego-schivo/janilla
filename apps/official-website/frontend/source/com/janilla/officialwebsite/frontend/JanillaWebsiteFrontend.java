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
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.janilla.blanktemplate.frontend.DownloadResourcesProvider;
import com.janilla.frontend.web.Frontend;
import com.janilla.http.HttpClient;
import com.janilla.http.HttpHandler;
import com.janilla.http.HttpRequest;
import com.janilla.ioc.DiFactory;
import com.janilla.ioc.Ioc;
import com.janilla.java.Java;
import com.janilla.java.SimpleLogger;
import com.janilla.officialwebsite.JanillaWebsiteDomain;
import com.janilla.web.NotFoundException;
import com.janilla.web.PackageResourcesProvider;
import com.janilla.web.WebApp;
import com.janilla.web.WebAppHandlerFactory;
import com.janilla.websitetemplate.frontend.WebsiteFrontend;

public class JanillaWebsiteFrontend extends WebsiteFrontend<JanillaWebsiteFrontendConfig, JanillaWebsiteDomain> {

	private static final Logger LOGGER = System.getLogger(JanillaWebsiteFrontend.class.getName());

	public static Stream<Class<?>> diTypes() {
		return Stream.of(WebsiteFrontend.diTypes(), Java.getPackageTypes("com.janilla.officialwebsite"),
				Java.getPackageTypes("com.janilla.officialwebsite.frontend")).flatMap(x -> x);
	};

	public static void main(String[] args) {
		SimpleLogger.prefix = () -> {
			interface A {
				StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
			}
			var f = A.WALKER.walk(ff -> ff.dropWhile(x -> !x.getDeclaringClass().equals(System.Logger.class))
					.dropWhile(x -> x.getDeclaringClass().equals(System.Logger.class)).findFirst().get());
			return f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1) + "." + f.getMethodName();
		};

		LOGGER.log(Level.INFO, "pid={0}, path={1}", String.valueOf(ProcessHandle.current().pid()),
				Path.of("").toAbsolutePath());

		var a = new WebApp[1];
		var f = Ioc.diFactory(diTypes().toList(), () -> a[0]);
		var cfg = newConfig(new Class<?>[] { JanillaWebsiteFrontend.class }, args.length != 0 ? args[0] : null, f);
		var ctx = (Consumer<Object>) x -> a[0] = (WebApp<?, ?>) x;
		f.newInstance(f.classFor(WebApp.class), Java.hashMap("config", cfg, "diFactory", f, "context", ctx));
		serve(a[0]);
	}

	protected final Map<String, Frontend<?, ?>> frontends = new ConcurrentHashMap<>();

	public JanillaWebsiteFrontend(JanillaWebsiteFrontendConfig config, DiFactory diFactory, Consumer<Object> context,
			HttpClient httpClient) {
		super(config, diFactory, context, httpClient);
	}

	public Frontend<?, ?> frontend(HttpRequest request) {
		var id = config.appResolution().id(request);
		return id != null && !id.isBlank() ? frontends.computeIfAbsent(id, _ -> {
			var lp = ((ApiClientImpl) apiClient).apps().read(id, null, null, null, null, null);
			var a = lp != null && lp.totalSize() != 0 ? lp.elements().getFirst() : null;
			LOGGER.log(Level.DEBUG, "a={0}", a);

			if (a == null)
				return null;
			try {
				var c = Class.forName(a.frontend());
				LOGGER.log(Level.DEBUG, "c={0}", c);

				@SuppressWarnings("unchecked")
				var tt = ((Stream<Class<?>>) c.getDeclaredMethod("diTypes").invoke(null)).toList();
				var a2 = new WebApp[1];
				var dif = Ioc.diFactory(tt, () -> a2[0]);
				var cfg = newConfig(Stream.of(toConfigMap(c), (Map<?, ?>) config.frontends().get(a.id()))
						.filter(x -> x != null).toArray(Map<?, ?>[]::new), dif);
				var ctx = (Consumer<Object>) x -> a2[0] = (WebApp<?, ?>) x;
				return (Frontend<?, ?>) dif.newInstance(c,
						Java.hashMap("config", cfg, "diFactory", dif, "context", ctx, "httpClient", httpClient));
			} catch (ReflectiveOperationException e) {
				throw new RuntimeException(e);
			}
		}) : null;
	}

	@Override
	protected HttpHandler newHttpHandler() {
		var hf = diFactory.newInstance(diFactory.classFor(WebAppHandlerFactory.class));
		return x -> {
			var f = (Frontend<?, ?>) JanillaWebsiteDomain.WEB_APP.orElse(this);
			var h = f == this ? hf.newHandler(Objects.requireNonNullElse(x.exception(), x.request())) : f.httpHandler();
			if (h == null)
				throw new NotFoundException(
						x.request().getHeaderValue(":method") + " " + x.request().getHeaderValue(":path"));
			return ScopedValue.where(SCOPED, f).call(() -> h.handle(x));
		};
	}

	@Override
	protected void putResourcePrefixes() {
		super.putResourcePrefixes();

		resourcesProviders.put(new PackageResourcesProvider("com.janilla.websitetemplate.frontend"), "/website");
		resourcesProviders.put(
				diFactory.newInstance(DownloadResourcesProvider.class, Map.of("url", GEIST_FONT_DOWNLOAD)), "/website");
		resourcesProviders.put(new PackageResourcesProvider("com.janilla.officialwebsite.frontend"), "");
	}
}
