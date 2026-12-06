package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SDTest {

    @Test
    public void testSetType() {
        // Arrange: create a JsonValue instance with a null underlying value.
        JsonValue jsonValue = new JsonValue(null);

        // Act: set the type to a known concrete class (java.util.List in this case).
        Type expectedType = List.class;
        jsonValue.setType(expectedType);

        // Assert: the type stored inside the JsonValue must be the one we set.
        assertEquals("The type returned by getType() should match the one set via setType()", 
                     expectedType, jsonValue.getType());

        // Additionally, JsonValue keeps a cached class name for the type.
        // Verify that the class name reflects the type we assigned.
        assertEquals("The cached class name should correspond to the type's name",
                     List.class.getName(), jsonValue.getClassName());
    }
}
