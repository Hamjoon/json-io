package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SDTest {

    @Test
    public void testSetType() throws Exception {
        // Create a fresh JsonValue instance (default constructor is available in json‑io)
        JsonValue jsonValue = new JsonValue();

        // First type assignment
        Type firstType = String.class;
        jsonValue.setType(firstType);

        // Verify the internal 'type' field now holds the first type
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertEquals("The type should be set to String.class", firstType, typeField.get(jsonValue));

        // Second type assignment – change the type to something else
        Type secondType = List.class;   // using java.util.List as a different Type
        jsonValue.setType(secondType);

        // Verify the internal field reflects the new type
        assertEquals("The type should be updated to List.class", secondType, typeField.get(jsonValue));
    }
}
