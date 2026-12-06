package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link CharacterPrimArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CharacterPrimArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the factory and a JsonObject that holds a simple String.
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jObjString = new JsonObject();

        // JsonObject stores the raw JSON value in a package‑private field `value`.
        // Use reflection to set it because the test resides in a different package.
        Field valueField = JsonObject.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(jObjString, "json-io");

        // Act – invoke the factory with a char[] target type.
        Object resultFromString = factory.newInstance(char[].class, jObjString, (Resolver) null);

        // Assert – the result must be a char[] with the same characters as the source string.
        assertTrue("Result should be a char[]", resultFromString instanceof char[]);
        char[] expectedFromString = "json-io".toCharArray();
        assertArrayEquals("Char array created from String value is incorrect",
                expectedFromString, (char[]) resultFromString);

        // -----------------------------------------------------------------
        // Arrange – now test the case where the JsonObject holds a List of
        // single‑character strings (the format used by json‑io for char arrays).
        JsonObject jObjList = new JsonObject();
        List<String> charList = Arrays.asList("J", "S", "O", "N");
        valueField.set(jObjList, charList);

        // Act – invoke the factory again.
        Object resultFromList = factory.newInstance(char[].class, jObjList, (Resolver) null);

        // Assert – the factory should have converted each list element to a char.
        assertTrue("Result should be a char[]", resultFromList instanceof char[]);
        char[] expectedFromList = new char[]{'J', 'S', 'O', 'N'};
        assertArrayEquals("Char array created from List<String> value is incorrect",
                expectedFromList, (char[]) resultFromList);

        // -----------------------------------------------------------------
        // Negative test – if the JsonObject contains an unsupported value type,
        // the factory is expected to throw a JsonIoException.
        JsonObject jObjBad = new JsonObject();
        valueField.set(jObjBad, 12345); // an Integer is not a valid source for a char[]

        try {
            factory.newInstance(char[].class, jObjBad, (Resolver) null);
            fail("Expected JsonIoException when providing an unsupported JsonObject value");
        } catch (JsonIoException ex) {
            // Expected path – verify the message mentions the target type.
            assertThat(ex.getMessage(), containsString("char"));
        }
    }
}
