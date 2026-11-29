package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#setValue(Object)}.
 */
public class JsonObject_setValue_10_STest {

    @Test
    public void testSetValue() {
        // Create a JsonObject instance using the default constructor.
        JsonObject jsonObject = new JsonObject();

        // Initially the value should be null.
        assertNull("Initial value should be null", jsonObject.getValue());

        // Set a simple String value and verify.
        String firstValue = "first";
        jsonObject.setValue(firstValue);
        assertEquals("Value should be the string that was set", firstValue, jsonObject.getValue());

        // Change the value to an Integer and verify the update.
        Integer secondValue = 42;
        jsonObject.setValue(secondValue);
        assertEquals("Value should be updated to the new integer", secondValue, jsonObject.getValue());

        // Set the value to a complex object (another JsonObject) and verify nesting works.
        JsonObject nested = new JsonObject();
        nested.setValue("nested");
        jsonObject.setValue(nested);
        assertThat("Value should now be a JsonObject instance", jsonObject.getValue(), Matchers.instanceOf(JsonObject.class));
        assertEquals("Nested JsonObject should retain its own value", "nested", ((JsonObject) jsonObject.getValue()).getValue());

        // Finally, set the value to null and ensure it clears correctly.
        jsonObject.setValue(null);
        assertNull("Value should be null after setting null", jsonObject.getValue());
    }
}
