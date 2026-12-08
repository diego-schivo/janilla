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
package com.janilla.backend.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;

import com.janilla.backend.sqlite.SqliteDatabase;
import com.janilla.backend.sqlite.TransactionalByteChannel;
import com.janilla.ioc.DiFactory;
import com.janilla.persistence.Entity;

public class PersistenceBuilder {

	protected final Path databaseFile;

	public PersistenceBuilder(Path databaseFile) {
		this.databaseFile = databaseFile;
	}

	public Persistence build(List<Class<? extends Entity<?>>> storables, DiFactory diFactory) {
		var d = createDatabase();
		return new DefaultPersistence(d, storables, diFactory);
	}

	public Persistence build(DiFactory diFactory) {
		var d = createDatabase();
//		IO.println("PersistenceBuilder.build, d=" + d);
		var p = diFactory.newInstance(diFactory.classFor(Persistence.class), Map.of("database", d));
//		IO.println("PersistenceBuilder.build, p=" + p);
		return p;
	}

	protected SqliteDatabase createDatabase() {
		var n1 = databaseFile.getFileName().toString();
		var n2 = n1.substring(0, n1.lastIndexOf('.')) + ".dbt";
		TransactionalByteChannel ch;
		try {
			var d = Files.createDirectories(databaseFile.getParent());
			var f1 = d.resolve(n1);
			var oo1 = !Files.exists(f1)
					? new OpenOption[] { StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE }
					: Files.isWritable(f1) ? new OpenOption[] { StandardOpenOption.READ, StandardOpenOption.WRITE }
							: new OpenOption[] { StandardOpenOption.READ };
			var f2 = d.resolve(n2);
			var oo2 = !Files.exists(f2)
					? new OpenOption[] { StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE }
					: Files.isWritable(f2) ? new OpenOption[] { StandardOpenOption.READ, StandardOpenOption.WRITE }
							: new OpenOption[] { StandardOpenOption.READ };
			ch = new TransactionalByteChannel(FileChannel.open(f1, oo1), FileChannel.open(f2, oo2));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return new SqliteDatabase(ch, 4096, 0, 1000);
	}
}
