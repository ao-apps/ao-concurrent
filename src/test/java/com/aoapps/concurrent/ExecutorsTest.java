/*
 * ao-concurrent - Concurrent programming utilities.
 * Copyright (C) 2026  AO Industries, Inc.
 *     support@aoindustries.com
 *     7262 Bull Pen Cir
 *     Mobile, AL 36695
 *
 * This file is part of ao-concurrent.
 *
 * ao-concurrent is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * ao-concurrent is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with ao-concurrent.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.aoapps.concurrent;

import static org.junit.Assert.assertSame;

import com.aoapps.lang.i18n.ThreadLocale;
import java.util.Locale;
import java.util.concurrent.Future;
import org.junit.Test;

/**
 * Tests {@link Executors}.
 */
public class ExecutorsTest {

  private void doThreadLocaleTest(Executor executor) throws Exception {
    Locale defaultLocale = ThreadLocale.get();
    Locale threadLocale = defaultLocale.equals(Locale.ENGLISH) ? Locale.FRENCH : Locale.ENGLISH;
    Locale thirdLocale = defaultLocale.equals(Locale.JAPANESE) ? Locale.GERMAN : Locale.JAPANESE;
    ThreadLocale.run(threadLocale, Exception.class, () -> {
      Future<?> future = executor.submit(() -> {
        assertSame("Thread locale changed for task", threadLocale, ThreadLocale.get());
      });
      assertSame("Thread locale not changed on submit", threadLocale, ThreadLocale.get());
      ThreadLocale.set(thirdLocale);
      future.get();
      assertSame("Thread locale restored on task completion", thirdLocale, ThreadLocale.get());
    });
    assertSame("Thread locale restored", defaultLocale, ThreadLocale.get());
  }

  @Test
  public void testThreadLocale() throws Exception {
    try (Executors executors = new Executors()) {
      doThreadLocaleTest(executors.getPerProcessor());
      doThreadLocaleTest(executors.getSequential());
      doThreadLocaleTest(executors.getUnbounded());
    }
  }
}
