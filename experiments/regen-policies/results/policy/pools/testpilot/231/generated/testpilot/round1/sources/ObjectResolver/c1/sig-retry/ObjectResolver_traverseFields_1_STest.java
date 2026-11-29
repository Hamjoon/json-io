package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ObjectResolver#traverseFields(com.cedarsoftware.io.JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_STest {

    // Simple POJO used for the test
    public static class Sample {
        public int a = 5;                 // public field
        private String b = "secret";      // private field
        transient double ignored = 3.14; // transient fields are ignored by json‑io
    }

    @Test
    public void testTraverseFields() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        Sample sample = new Sample();

        // JsonObject is essentially a Map<String,Object>
        JsonObject jsonObj = new JsonObject();

        // Mock the three constructor arguments required by the current ObjectResolver
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Create the ObjectResolver instance using the current constructor signature
        ObjectResolver resolver = new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // The resolver expects the target object and the JsonObject to be set.
        // These fields are private, so we set them via reflection.
        Field objField = ObjectResolver.class.getDeclaredField("obj");
        objField.setAccessible(true);
        objField.set(resolver, sample);

        Field jsonField = ObjectResolver.class.getDeclaredField("jsonObj");
        jsonField.setAccessible(true);
        jsonField.set(resolver, jsonObj);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The JsonObject should now contain entries for the non‑transient fields
        assertThat(jsonObj.keySet(), Matchers.hasItems("a", "b"));
        assertEquals(5, jsonObj.get("a"));
        assertEquals("secret", jsonObj.get("b"));

        // Transient fields must not be present
        assertFalse("Transient field should be ignored", jsonObj.containsKey("ignored"));
    }
}
