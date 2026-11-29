package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReaderResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonReader_resolveObjects_4_SBDTest {

    @Test
    public void testResolveObjects() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the internal collaborators of JsonReader
        JsonReaderResolver mockResolver = mock(JsonReaderResolver.class);
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        when(mockReadOptions.isCloseStream()).thenReturn(false);

        // Create a simple JsonObject that will be passed to resolveObjects
        JsonObject jsonObj = new JsonObject();               // empty object
        // The resolver will be asked to convert this JsonObject to a Java object.
        // We make it return a known sentinel value.
        String expected = "resolved-value";
        when(mockResolver.toJavaObjects(eq(jsonObj), any(Type.class))).thenReturn(expected);

        // Create a JsonReader instance that calls real methods (CALLS_REAL_METHODS)
        JsonReader reader = Mockito.mock(JsonReader.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mocked fields via reflection (they are protected in the real class)
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        Field readOptionsField = JsonReader.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(reader, mockReadOptions);

        Field isRootField = JsonReader.class.getDeclaredField("isRoot");
        isRootField.setAccessible(true);
        isRootField.setBoolean(reader, true);   // simulate root deserialization

        // Obtain the protected method resolveObjects via reflection
        Method resolveMethod = JsonReader.class.getDeclaredMethod("resolveObjects", JsonObject.class, Type.class);
        resolveMethod.setAccessible(true);

        // ----- Act -----------------------------------------------------------
        Object actual = resolveMethod.invoke(reader, jsonObj, null); // rootType == null

        // ----- Assert ---------------------------------------------------------
        // The value returned must be the one supplied by the mocked resolver
        assertEquals("The resolved object should be the one returned by the resolver",
                     expected, actual);

        // Verify that the resolver was asked to convert the JsonObject using the
        // type inferred from the JsonObject (Object.class in this case)
        verify(mockResolver, times(1)).toJavaObjects(eq(jsonObj), any(Type.class));

        // Because isRoot was true, the resolver's cleanup() method must be called
        verify(mockResolver, times(1)).cleanup();
    }
}
