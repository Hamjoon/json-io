package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonValue and populate it with a value and a type
        JsonValue jsonValue = new JsonValue();
        jsonValue.setValue("sample");
        jsonValue.setType(String.class);

        // Verify the initial state is as expected
        assertEquals("sample", jsonValue.getValue());
        assertEquals(String.class, jsonValue.getType());

        // Act: clear the JsonValue
        jsonValue.clear();

        // Assert: after clear both value and type should be null
        assertNull("Value should be null after clear()", jsonValue.getValue());
        assertNull("Type should be null after clear()", jsonValue.getType());
    }
}
