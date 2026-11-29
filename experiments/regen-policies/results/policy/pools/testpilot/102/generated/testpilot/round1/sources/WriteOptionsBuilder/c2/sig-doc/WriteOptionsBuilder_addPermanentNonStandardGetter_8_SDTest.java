package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests that {@link WriteOptionsBuilder#addPermanentNonStandardGetter(Class, String, String)}
 * correctly registers a non‑standard getter so that it is used when objects are written to JSON.
 */
public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDTest {

    @Test
    public void testAddPermanentNonStandardGetter() {
        // A simple POJO that does NOT follow the JavaBean naming convention for the property "foo".
        class TestClass {
            // Non‑standard getter name (does not match "getFoo")
            public int getFooBar() {
                return 42;
            }
        }

        // Register the non‑standard getter globally.
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestClass.class, "foo", "getFooBar");

        // Serialize an instance of the class to JSON using the default writer (which picks up permanent getters).
        String json = JsonWriter.objectToJson(new TestClass());

        // Verify that the JSON contains the expected property name and value.
        assertThat("JSON should contain the non‑standard property 'foo' with value 42",
                json, Matchers.containsString("\"foo\":42"));
    }
}
