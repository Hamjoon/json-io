package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonReader;
import com.cedarsoftware.util.io.JsonReader.ReadOptions;
import com.cedarsoftware.util.io.JsonReaderResolver;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class JsonReader_resolveObjects_4_SBTest {

    @Test
    public void testResolveObjects() throws Exception {
        // ----- arrange -------------------------------------------------------
        JsonObject jsonObject = new JsonObject();               // empty JsonObject

        // mock the resolver – it will be called by JsonReader.resolveObjects(...)
        JsonReaderResolver resolver = mock(JsonReaderResolver.class);
        when(resolver.toJavaObjects(eq(jsonObject), any(Type.class)))
                .thenReturn("resolvedValue");

        // mock the ReadOptions – we only need the isCloseStream() value
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isCloseStream()).thenReturn(false);

        // create a concrete JsonReader (the protected method is in the superclass)
        TestableJsonReader reader = new TestableJsonReader(readOptions);

        // inject the mocked collaborators via reflection (fields are package‑private/protected)
        java.lang.reflect.Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, resolver);

        java.lang.reflect.Field isRootField = JsonReader.class.getDeclaredField("isRoot");
        isRootField.setAccessible(true);
        isRootField.setBoolean(reader, true);                  // trigger cleanup in finally

        // ----- act -----------------------------------------------------------
        Object result = reader.callResolveObjects(jsonObject, null); // rootType == null

        // ----- assert --------------------------------------------------------
        assertEquals("resolvedValue", result);
        // verify that the resolver's cleanup method was invoked because isRoot == true
        verify(resolver, times(1)).cleanup();
    }

    /**
     * Subclass that simply exposes the protected {@code resolveObjects} method
     * for testing purposes.
     */
    private static class TestableJsonReader extends JsonReader {
        TestableJsonReader(ReadOptions options) {
            super(options); // JsonReader has a constructor that accepts ReadOptions
        }

        Object callResolveObjects(JsonObject rootObj, Type rootType) {
            return super.resolveObjects(rootObj, rootType);
        }
    }
}
