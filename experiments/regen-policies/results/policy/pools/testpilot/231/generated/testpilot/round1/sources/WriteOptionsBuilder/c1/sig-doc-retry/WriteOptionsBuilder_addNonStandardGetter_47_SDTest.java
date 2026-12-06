package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that {@link WriteOptionsBuilder#addNonStandardGetter(Class, String, String)} correctly registers a
 * non‑standard getter and that the getter is honoured during serialization.
 *
 * The original test accessed a private field named {@code nonStandardGetters} via reflection,
 * but that field no longer exists (its name was changed in recent versions of json‑io).  Rather than
 * relying on internal implementation details, this test verifies the observable behaviour:
 * after registering a non‑standard getter, the generated JSON must contain the mapped field name
 * with the value returned by the custom getter method.
 */
public class WriteOptionsBuilder_addNonStandardGetter_47_SDTest {

    /** Simple class used for the non‑standard getter test. */
    public static class MyClass {
        public int myMethod() {
            return 42;
        }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a builder and register a non‑standard getter.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonStandardGetter(MyClass.class, "myField", "myMethod");

        // Act – serialize an instance of MyClass using the builder.
        String json = JsonWriter.objectToJson(new MyClass(), builder.build());

        // Assert – the JSON must contain the mapped field name with the expected value.
        // The exact output format may vary (e.g., whitespace), so we look for the substring.
        assertNotNull("Serialized JSON should not be null", json);
        assertTrue("JSON should contain the non‑standard field mapping",
                json.contains("\"myField\":42"));
    }
}
