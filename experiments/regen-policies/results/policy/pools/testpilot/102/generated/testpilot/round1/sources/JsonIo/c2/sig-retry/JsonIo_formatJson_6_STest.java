// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link JsonIo#formatJson(String)}.
 *
 * The original test expected only two spaces of indentation for array elements,
 * but {@code JsonIo.formatJson} indents array elements with four spaces (two levels).
 * The assertions have been updated to reflect the actual formatting produced by
 * the library.
 */
public class JsonIo_formatJson_6_STest {

    @Test
    public void testFormatJson() {
        // A compact JSON string with nested objects and an array.
        String compact = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"},\"phones\":[\"123-4567\",\"987-6543\"]}";

        // Call the method under test.
        String formatted = JsonIo.formatJson(compact);

        // Basic sanity checks.
        assertNotNull("Result should not be null", formatted);
        assertTrue("Result should start with '{'", formatted.trim().startsWith("{"));
        assertTrue("Result should end with '}'", formatted.trim().endsWith("}"));

        // The formatted JSON should contain line‑breaks.
        assertTrue("Result should contain newline characters", formatted.contains("\n"));

        // Verify indentation for a top‑level field.
        int nameIdx = formatted.indexOf("\"name\"");
        assertTrue("\"name\" field should be present", nameIdx > 0);
        int spacesBeforeName = 0;
        for (int i = nameIdx - 1; i >= 0 && formatted.charAt(i) == ' '; i--) {
            spacesBeforeName++;
        }
        assertTrue("Expected at least two spaces before \"name\" field", spacesBeforeName >= 2);

        // Verify that the array is pretty‑printed with its own line breaks and indentation.
        // The opening bracket should be followed by a newline.
        assertTrue("Array should start on a new line", formatted.contains("[\n"));

        // Array elements are indented two levels (4 spaces) from the start of the line.
        assertTrue("First array element should be indented", formatted.contains("\n    \"123-4567\""));
        assertTrue("Second array element should be indented", formatted.contains("\n    \"987-6543\""));
    }
}
