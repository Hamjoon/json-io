package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class Resolver_getReadOptions_1_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver} class.
     * All abstract methods are overridden with simple stub implementations
     * that return {@code null} (or the supplied argument where appropriate).
     */
    private static class TestResolver extends Resolver {
        public TestResolver(JsonReader jsonReader) {
            super(jsonReader);
        }

        @Override
        public Class<?> resolveClass(String className) {
            return null;
        }

        @Override
        public Object resolveObject(Object obj) {
            return obj;
        }

        @Override
        public Object resolveEnum(Object obj) {
            return obj;
        }

        @Override
        public Object resolveMap(Object obj) {
            return obj;
        }

        @Override
        public Object resolveCollection(Object obj) {
            return obj;
        }

        @Override
        public Object resolveArray(Object obj) {
            return obj;
        }

        @Override
        public Object resolvePrimitive(Object obj) {
            return obj;
        }

        @Override
        public Object resolveReference(Object obj) {
            return obj;
        }

        @Override
        public Object resolveUnknown(Object obj) {
            return obj;
        }
    }

    @Test
    public void testGetReadOptions() {
        // Arrange: create a concrete ReadOptions instance (anonymous subclass)
        ReadOptions readOptions = new ReadOptions() {
            // no additional behaviour needed for this test
        };

        // JsonReader expects an InputStream; supply a simple empty JSON document.
        ByteArrayInputStream jsonStream = new ByteArrayInputStream(
                "{}".getBytes(StandardCharsets.UTF_8));

        JsonReader jsonReader = new JsonReader(jsonStream, readOptions);

        // Act: create a concrete Resolver and retrieve its ReadOptions
        Resolver resolver = new TestResolver(jsonReader);
        ReadOptions result = resolver.getReadOptions();

        // Assert: the Resolver should return the exact same ReadOptions instance
        assertSame("Resolver should return the ReadOptions supplied to JsonReader",
                readOptions, result);
    }
}
