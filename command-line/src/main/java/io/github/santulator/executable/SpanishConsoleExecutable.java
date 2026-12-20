/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.executable;

import com.google.inject.Guice;
import com.google.inject.Injector;

import java.nio.file.Path;
import java.util.Locale;

public final class SpanishConsoleExecutable {
    private SpanishConsoleExecutable() {
        // Prevent instantiation - all methods are static
    }

    public static void main(final String[] args) {
        Injector injector = Guice.createInjector(new SantaModule(Locale.forLanguageTag("es")));
        SimpleSantaRunner runner = injector.getInstance(SimpleSantaRunner.class);

        runner.run(Path.of(args[0]), Path.of(args[1]));
    }
}
