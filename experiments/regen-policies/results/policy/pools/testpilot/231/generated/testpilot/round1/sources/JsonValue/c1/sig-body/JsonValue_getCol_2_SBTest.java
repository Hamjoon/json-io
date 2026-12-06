package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() throws Exception {
        // Arrange: create a JsonValue instance and set its private 'col' field via reflection
        JsonValue jsonValue = new JsonValue();
        Field colField = JsonValue.class.getDeclaredField("col");
        colField.setAccessible(true);
        int expectedCol = 123;
        colField.setInt(jsonValue, expectedCol);

        // Act & Assert: getCol() should return the value we set
        assertEquals(expectedCol, jsonValue.getCol());
    }
}
