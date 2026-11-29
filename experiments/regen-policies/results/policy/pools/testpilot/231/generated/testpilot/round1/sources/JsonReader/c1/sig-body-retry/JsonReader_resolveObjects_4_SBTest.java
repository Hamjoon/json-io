package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.fail;

/**
 * Fixed version of {@code JsonReader_resolveObjects_4_SBTest}.
 *
 * The original test relied on internal classes {@code JsonReaderResolver} and
 * {@code JsonReaderOptions} that are not part of the public API of the current
 * json‑io version.  This replacement uses the public {@code Resolver} and
 * {@code ReadOptions} abstractions and provides simple test doubles that record
 * the interactions required for the assertions.
 */
public class JsonReader_resolveObjects_4_SBTest {

    /** Simple {@link Resolver} implementation that can be instructed to return a value
     *  or to throw an exception.  It also records whether {@code cleanup()} was called. */
    private static class TestResolver implements Resolver {
        Object toReturn;
        RuntimeException toThrow;
        boolean cleanupCalled = false;

        @Override
        public Object toJavaObjects(JsonObject jsonObject, Type type) {
            if (toThrow != null) {
                throw toThrow;
            }
            return toReturn;
        }

        @Override
        public void cleanup() {
            cleanupCalled = true;
        }
    }

    /** Minimal {@link ReadOptions} subclass – we only need the {@code isCloseStream()}
     *  flag for the error‑handling path. */
    private static class TestReadOptions extends ReadOptions {
        @Override
        public boolean isCloseStream() {
            return false;               // the test never wants the stream closed automatically
        }
    }

    @Test
    public void testResolveObjects() throws Exception {
        /* -------------------------------------------------
         *  Arrange – create a JsonReader instance with all
         *  its collaborators replaced by test doubles.
         * ------------------------------------------------- */
        TestResolver resolver = new TestResolver();
        TestReadOptions readOptions = new TestReadOptions();

        // JsonReader has a constructor that accepts a Resolver; we use it.
        JsonReader reader = new JsonReader(resolver) {
            // The close() method is protected in JsonReader; provide a no‑op
            // implementation so that the test does not attempt to close any stream.
            @Override
            protected void close() { /* no‑op */ }
        };

        // Mark this reader as the root so that cleanup() is invoked.
        Field isRootField = JsonReader.class.getDeclaredField("isRoot");
        isRootField.setAccessible(true);
        isRootField.set(reader, true);

        // Replace the read options with our test double (the field type is ReadOptions).
        Field optionsField = JsonReader.class.getDeclaredField("readOptions");
        optionsField.setAccessible(true);
        optionsField.set(reader, readOptions);

        // Mock a JsonObject – its getType() method is used when the caller
        // does not supply an explicit root type.
        JsonObject jsonObjectMock = new JsonObject(null, null, null, null);
        // The getType() method returns null by default, which matches the original test.

        /* -------------------------------------------------
         *  Scenario 1 – normal conversion
         * ------------------------------------------------- */
        String expected = "converted‑value";
        resolver.toReturn = expected;          // make the resolver return the sentinel value

        // Access the protected method via reflection.
        Method resolveMethod = JsonReader.class.getDeclaredMethod(
                "resolveObjects", JsonObject.class, Type.class);
        resolveMethod.setAccessible(true);
        Object actual = resolveMethod.invoke(reader, jsonObjectMock, null);

        // Verify the conversion result and that cleanup() was called.
        assertThat(actual, is((Object) expected));
        assertThat(resolver.cleanupCalled, is(true));

        /* -------------------------------------------------
         *  Scenario 2 – exception handling
         * ------------------------------------------------- */
        // Prepare a fresh resolver that throws a RuntimeException.
        TestResolver throwingResolver = new TestResolver();
        throwingResolver.toThrow = new RuntimeException("boom");

        // Inject the throwing resolver.
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, throwingResolver);

        // Reset the cleanup flag.
        throwingResolver.cleanupCalled = false;

        try {
            resolveMethod.invoke(reader, jsonObjectMock, null);
            fail("Expected a JsonIoException to be thrown");
        } catch (Exception e) {
            // The reflection wrapper throws an InvocationTargetException; unwrap to get the cause.
            Throwable cause = e.getCause();
            assertThat(cause, instanceOf(JsonIoException.class));
            // The original message should be wrapped.
            assertThat(cause.getMessage(), containsString("boom"));
        }

        // cleanup() must have been called in the finally block.
        assertThat(throwingResolver.cleanupCalled, is(true));
    }
}
