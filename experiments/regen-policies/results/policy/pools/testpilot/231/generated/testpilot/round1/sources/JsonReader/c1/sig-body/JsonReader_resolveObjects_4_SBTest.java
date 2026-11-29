package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReaderResolver;
import com.cedarsoftware.io.JsonReaderOptions;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonReader_resolveObjects_4_SBTest {

    @Test
    public void testResolveObjects() throws Exception {
        /* -------------------------------------------------
         *  Arrange – create a JsonReader instance with all
         *  its collaborators mocked so that we can focus on
         *  the behaviour of resolveObjects().
         * ------------------------------------------------- */
        // Mock the JsonReaderResolver – the component that actually
        // converts a JsonObject into a Java object.
        JsonReaderResolver resolverMock = Mockito.mock(JsonReaderResolver.class);
        // Mock the JsonReaderOptions – only the isCloseStream() flag is
        // consulted in the error‑handling path.
        JsonReaderOptions optionsMock = Mockito.mock(JsonReaderOptions.class);
        Mockito.when(optionsMock.isCloseStream()).thenReturn(false);

        // Create a concrete JsonReader (the class is not abstract) and
        // inject the mocks via reflection (the fields are protected).
        JsonReader reader = new JsonReader() {
            // The close() method is protected in JsonReader; provide a no‑op
            // implementation so that the test does not attempt to close any stream.
            @Override
            protected void close() { /* no‑op */ }
        };

        // isRoot flag – the cleanup() method is only called when this flag is true.
        Field isRootField = JsonReader.class.getDeclaredField("isRoot");
        isRootField.setAccessible(true);
        isRootField.set(reader, true);

        // Inject the mocked resolver.
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, resolverMock);

        // Inject the mocked read options.
        Field optionsField = JsonReader.class.getDeclaredField("readOptions");
        optionsField.setAccessible(true);
        optionsField.set(reader, optionsMock);

        // Mock a JsonObject – its getType() method is used when the caller
        // does not supply an explicit root type.
        JsonObject jsonObjectMock = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObjectMock.getType()).thenReturn(null);

        /* -------------------------------------------------
         *  Scenario 1 – normal conversion
         * ------------------------------------------------- */
        // The resolver should return a known sentinel value.
        String expected = "converted‑value";
        Mockito.when(resolverMock.toJavaObjects(jsonObjectMock, Object.class))
               .thenReturn(expected);

        // Invoke the protected method via reflection.
        Method resolveMethod = JsonReader.class.getDeclaredMethod(
                "resolveObjects", JsonObject.class, Type.class);
        resolveMethod.setAccessible(true);
        Object actual = resolveMethod.invoke(reader, jsonObjectMock, null);

        // Verify the conversion result and that cleanup() was called.
        assertThat(actual, is((Object) expected));
        Mockito.verify(resolverMock, Mockito.times(1)).cleanup();

        /* -------------------------------------------------
         *  Scenario 2 – exception handling
         * ------------------------------------------------- */
        // Reset the resolver mock for a fresh interaction.
        Mockito.reset(resolverMock);
        // Simulate an unexpected runtime exception from the resolver.
        RuntimeException runtimeEx = new RuntimeException("boom");
        Mockito.when(resolverMock.toJavaObjects(jsonObjectMock, Object.class))
               .thenThrow(runtimeEx);
        // Ensure cleanup() will still be called even when an exception occurs.
        Mockito.doNothing().when(resolverMock).cleanup();

        try {
            resolveMethod.invoke(reader, jsonObjectMock, null);
            fail("Expected a JsonIoException to be thrown");
        } catch (Exception e) {
            // The reflection wrapper throws an InvocationTargetException;
            // unwrap to get the cause.
            Throwable cause = e.getCause();
            assertThat(cause, instanceOf(JsonIoException.class));
            // The original message should be wrapped.
            assertThat(cause.getMessage(), containsString("boom"));
        }

        // cleanup() must have been called in the finally block.
        Mockito.verify(resolverMock, Mockito.times(1)).cleanup();
    }
}
