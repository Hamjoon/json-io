package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // Arrange ------------------------------------------------------------
        Sample sample = new Sample();

        // JsonObject is essentially a Map<String,Object>
        JsonObject jsonObj = new JsonObject();

        // Mock the JsonReader and JsonWriter – they are not used by traverseFields
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        JsonWriter mockWriter = Mockito.mock(JsonWriter.class);

        // Create the ObjectResolver instance. The constructor used by json‑io is:
        // ObjectResolver(JsonReader reader, JsonWriter writer, Object obj, JsonObject jsonObj)
        ObjectResolver resolver = new ObjectResolver(mockReader, mockWriter, sample, jsonObj);

        // Act ----------------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // Assert -------------------------------------------------------------
        // The JsonObject should now contain entries for the non‑transient fields
        assertThat(jsonObj.keySet(), Matchers.hasItems("a", "b"));
        assertEquals(5, jsonObj.get("a"));
        assertEquals("secret", jsonObj.get("b"));

        // Transient fields must not be present
        assertFalse("Transient field should be ignored", jsonObj.containsKey("ignored"));
    }
}
