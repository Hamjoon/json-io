package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReaderResolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonReader_toJavaObjects_3_SBTest {

    @Test
    public void testToJavaObjects() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a JsonReader instance (uses the default constructor)
        JsonReader reader = new JsonReader();

        // Mock the JsonObject that will be passed as the root
        JsonObject rootObj = Mockito.mock(JsonObject.class);

        // Mock the resolver that JsonReader uses internally
        JsonReaderResolver resolver = Mockito.mock(JsonReaderResolver.class);
        // When resolver.toJavaObjects is called, return a known value
        String expected = "resolvedValue";
        Mockito.when(resolver.toJavaObjects(rootObj, String.class)).thenReturn(expected);

        // Inject the mock resolver into the JsonReader instance via reflection
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, resolver);

        // Act ----------------------------------------------------------------
        // Invoke the protected method using reflection
        Method toJavaObjects = JsonReader.class.getDeclaredMethod(
                "toJavaObjects", JsonObject.class, Class.class);
        toJavaObjects.setAccessible(true);
        Object actual = toJavaObjects.invoke(reader, rootObj, String.class);

        // Assert -------------------------------------------------------------
        // Verify the returned value is the one supplied by the mock resolver
        assertEquals(expected, actual);

        // Verify that the resolver was called exactly once with the expected args
        Mockito.verify(resolver, Mockito.times(1))
                .toJavaObjects(rootObj, String.class);

        // Verify that cleanup() was called exactly once
        Mockito.verify(resolver, Mockito.times(1)).cleanup();
    }
}
