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
package com.janilla.addlicenseheader;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class AddLicenseHeader {

	private static final String APACHE2_PETCLINIC = """
			/*
			 * Copyright 2012-2025 the original author or authors.
			 * Copyright 2024-2026 Diego Schivo
			 *
			 * Licensed under the Apache License, Version 2.0 (the "License");
			 * you may not use this file except in compliance with the License.
			 * You may obtain a copy of the License at
			 *
			 *     http://www.apache.org/licenses/LICENSE-2.0
			 *
			 * Unless required by applicable law or agreed to in writing, software
			 * distributed under the License is distributed on an "AS IS" BASIS,
			 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
			 * See the License for the specific language governing permissions and
			 * limitations under the License.
			 */""";

	private static final String GPL2 = """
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
			 */""";

	private static final String MIT = """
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
			 */""";

	private static final String MIT_ACME_DASHBOARD = """
			/*
			 * MIT License
			 *
			 * Copyright (c) 2024 Vercel, Inc.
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
			 */""";

	private static final String MIT_ADDRESS_BOOK = """
			/*
			 * MIT License
			 *
			 * Copyright (c) React Training LLC 2015-2019
			 * Copyright (c) Remix Software Inc. 2020-2021
			 * Copyright (c) Shopify Inc. 2022-2023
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
			 */""";

	private static final String MIT_CONDUIT = """
			/*
			 * MIT License
			 *
			 * Copyright (c) 2021 Thinkster
			 * Copyright (c) 2026 c4ffein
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
			 */""";

	private static final String MIT_HOMES = """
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
			 */""";

	private static final String MIT_PAYLOAD = """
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
			 */""";

	private static final String MIT_TODOMVC = """
			/*
			 * MIT License
			 *
			 * Copyright (c) Addy Osmani, Sindre Sorhus, Pascal Hartig, Stephen Sawchuk.
			 * Copyright (c) 2024-2026 Diego Schivo
			 *
			 * Permission is hereby granted, free of charge, to any person obtaining a copy of
			 * this software and associated documentation files (the "Software"), to deal in
			 * the Software without restriction, including without limitation the rights to
			 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
			 * the Software, and to permit persons to whom the Software is furnished to do so,
			 * subject to the following conditions:
			 *
			 * The above copyright notice and this permission notice shall be included in all
			 * copies or substantial portions of the Software.
			 *
			 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
			 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
			 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
			 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
			 * IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
			 * CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
			 */""";

	public static void main(String[] args) throws Exception {
		var h = Map.<String, Object>ofEntries(Map.entry("janilla",
				Map.ofEntries(Map.entry("", GPL2.split("\n")),
						Map.entry(Path.of("apps/acme-dashboard"), MIT_ACME_DASHBOARD.split("\n")),
						Map.entry(Path.of("apps/address-book"), MIT_ADDRESS_BOOK.split("\n")),
						Map.entry(Path.of("apps/com"), MIT.split("\n")),
						Map.entry(Path.of("apps/conduit"), MIT_CONDUIT.split("\n")),
						Map.entry(Path.of("apps/homes"), MIT_HOMES.split("\n")),
						Map.entry(Path.of("apps/new-blank"), MIT_PAYLOAD.split("\n")),
						Map.entry(Path.of("apps/new-ecommerce"), MIT_PAYLOAD.split("\n")),
						Map.entry(Path.of("apps/new-website"), MIT_PAYLOAD.split("\n")),
						Map.entry(Path.of("apps/official-website"), MIT.split("\n")),
						Map.entry(Path.of("apps/petclinic"), APACHE2_PETCLINIC.split("\n")),
						Map.entry(Path.of("apps/todomvc"), MIT_TODOMVC.split("\n")),
						Map.entry(Path.of("templates/blank"), MIT_PAYLOAD.split("\n")),
						Map.entry(Path.of("templates/ecommerce"), MIT_PAYLOAD.split("\n")),
						Map.entry(Path.of("templates/website"), MIT_PAYLOAD.split("\n")))));
		var s = Path.of("").resolve("../../..").toAbsolutePath().normalize();
//		IO.println(s);
		Files.walkFileTree(s, new SimpleFileVisitor<>() {

			@Override
			public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
//				IO.println(dir);
				var n = dir.getFileName().toString();
				if (dir.getParent().equals(s)) {
					if (!h.containsKey(n))
						return FileVisitResult.SKIP_SUBTREE;
				}
				if (n.startsWith(".") || n.equals("src") || n.equals("bin") || n.equals("target"))
					return FileVisitResult.SKIP_SUBTREE;
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
				var n = file.getFileName().toString();
				if (!n.endsWith(".css") && !n.endsWith(".java") && !n.endsWith(".js"))
					return FileVisitResult.CONTINUE;
//				IO.println(file);
				var l = Files.readAllLines(file);
				var i = l.iterator();
				var c = new Consumer<String>() {

					int state;

					@Override
					public void accept(String t) {
						state = switch (state) {
						case 0 -> t.equals("/*") ? 1 : -1;
						case 1 -> t.startsWith(" *") ? t.equals(" */") ? 2 : 1 : -1;
						case 2 -> 3;
						default -> throw new RuntimeException();
						};
					}
				};
				var a = Stream.iterate(i.hasNext() ? i.next() : null, t -> {
					if (t == null)
						return false;
					c.accept(t);
					return c.state == 1 || c.state == 2;
				}, _ -> i.hasNext() ? i.next() : null).toArray(String[]::new);
				var f = s.relativize(file);
				var o = h.get(f.getName(0).toString());
				String[] b;
				if (o instanceof Map<?, ?> m) {
					b = (String[]) m.get("");
					var x = 0;
					for (var e : m.entrySet())
						if (e.getKey() instanceof Path k && k.getNameCount() > x
								&& f.getName(0).relativize(f).startsWith(k)) {
							b = (String[]) e.getValue();
							x = k.getNameCount();
						}
				} else
					b = (String[]) o;
				if (!Arrays.equals(a, b)) {
					IO.println(file);
					Files.write(file, Stream.concat(Arrays.stream(b), l.stream().skip(a.length)).toList());
				}
				return FileVisitResult.CONTINUE;
			}
		});
	}
}
