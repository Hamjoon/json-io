package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReaderResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests the protected {@code JsonReader#toJavaObjects(JsonObject, Class<T>)} method.
 * The test uses a concrete subclass that exposes the method as public and injects a
 * custom {@link JsonReaderResolver} implementation that records the arguments it receives
 * and returns a known value.
 */
public class JsonReader_toJavaObjects_3_SBTest {

    /**
     * A simple {@link JsonReaderResolver} that records the class it was asked to
     * convert to and returns a pre‑determined value.
     */
    private static class RecordingResolver extends JsonReaderResolver {
        private final Object returnValue;
        private Class<?> receivedClass;
        private final AtomicBoolean cleaned = new AtomicBoolean(false);

        RecordingResolver(Object returnValue) {
            this.returnValue = returnValue;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
            // Record the class that the JsonReader passed in.
            this.receivedClass = root;
            //noinspection unchecked
            return (T) returnValue;
        }

        @Override
        public void cleanup() {
            cleaned.set(true);
        }

        Class<?> getReceivedClass() {
            return receivedClass;
        }

        boolean isCleaned() {
            return cleaned.get();
        }
    }

    /**
     * A concrete subclass of {@link JsonReader} that makes the protected
     * {@code toJavaObjects} method publicly accessible for testing.
     */
    private static class TestableJsonReader extends JsonReader {
        TestableJsonReader(JsonReaderResolver resolver, ReadOptions options) {
            // The super class does not expose a public constructor that accepts
            // a resolver, so we use reflection to inject the fields after the
            // default construction.
            super();
            try {
                java.lang.reflect.Field resolverField = JsonReader.class.getDeclaredField("resolver");
                resolverField.setAccessible(true);
                resolverField.set(this, resolver);

                java.lang.reflect.Field optionsField = JsonReader.class.getDeclaredField("readOptions");
                optionsField.setAccessible(true);
                optionsField.set(this, options);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Public wrapper that forwards to the protected method under test.
         */
        public <T> T invokeToJavaObjects(JsonObject rootObj, Class<T> root) {
            return super.toJavaObjects(rootObj, root);
        }
    }

    @Test
    public void testToJavaObjects() {
        // Arrange ------------------------------------------------------------
        // The value that our custom resolver will return.
        final String expectedValue = "resolved-value";

        // Create a resolver that will return the expected value and remember the class it was asked to convert to.
        RecordingResolver resolver = new RecordingResolver(expectedValue);

        // ReadOptions are not used by the code path we are testing, but a non‑null instance is required.
        ReadOptions readOptions = new ReadOptions();

        // Build the JsonReader under test.
        TestableJsonReader reader = new TestableJsonReader(resolver, readOptions);

        // Build a JsonObject whose hinted Java type is String.class.
        JsonObject jsonObject = new JsonObject();
        // The JsonObject class has a protected field named "javaType".  We set it via reflection.
        try {
            java.lang.reflect.Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
            javaTypeField.setAccessible(true);
            javaTypeField.set(jsonObject, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set javaType on JsonObject for the test", e);
        }

        // Act ----------------------------------------------------------------
        // Pass a null root class so that JsonReader must use the hinted type from the JsonObject.
        String actual = reader.invokeToJavaObjects(jsonObject, null);

        // Assert -------------------------------------------------------------
        // Verify that the resolver was called with the hinted class (String.class).
        assertThat("Resolver should have been called with the hinted class",
                resolver.getReceivedClass(), is((Class<?>) String.class));

        // Verify that the value returned by the resolver is propagated back to the caller.
        assertThat("Returned value should be the one supplied by the resolver", actual, is(expectedValue));

        // Verify that cleanup() was called exactly once.
        assertTrue("Resolver.cleanup() should have been called", resolver.isCleaned());
    }
}
