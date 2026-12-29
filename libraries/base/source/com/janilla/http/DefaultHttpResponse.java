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
package com.janilla.http;

public class DefaultHttpResponse extends AbstractHttpMessage implements HttpResponse {

//	public int getStatus() {
//		var x = getHeaderValue(":status");
//		return x != null ? Integer.parseInt(x) : 0;
//	}
//
//	public void setStatus(int status) {
//		setHeaderValue(":status", status != 0 ? String.valueOf(status) : null);
//	}

	@Override
	public void addHeader(HeaderField header) {
		super.addHeader(header);
		if (header.name().equals(":status")) {
			var hh = getHeaders();
			var i = hh.indexOf(header);
			if (i != 0) {
				hh.remove(i);
				hh.add(0, header);
			}
		}
	}
}
