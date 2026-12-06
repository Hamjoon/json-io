package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SDTest {

    @Test
    public void testSetType() throws Exception {
        // Create a JsonValue instance (the constructor that accepts the raw value is public)
        JsonValue jsonValue = new JsonValue(null);

        // --------------------------------------------------------------------
        // 1) Simple (non‑generic) type
        // --------------------------------------------------------------------
        jsonValue.setType(String.class);

        // Verify the private field 'type' now holds String.class
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object typeFieldValue = typeField.get(jsonValue);
        assertEquals("The 'type' field should be set to String.class", String.class, typeFieldValue);

        // Verify the private field 'typeClass' now holds String.class as well
        Field typeClassField = JsonValue.class.getDeclaredField("typeClass");
        typeClassField.setAccessible(true);
        Object typeClassFieldValue = typeClassField.get(jsonValue);
        assertEquals("The 'typeClass' field should be set to String.class", String.class, typeClassFieldValue);

        // --------------------------------------------------------------------
        // 2) Generic type – List<String>
        // --------------------------------------------------------------------
        // Obtain a ParameterizedType representing List<String>
        Type genericListType = new ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        };

        jsonValue.setType(genericListType);

        // The 'type' field should now hold the ParameterizedType we passed
        Object genericTypeFieldValue = typeField.get(jsonValue);
        assertTrue("The 'type' field should be a ParameterizedType", genericTypeFieldValue instanceof ParameterizedType);
        assertEquals("The raw type of the stored ParameterizedType should be List", List.class,
                ((ParameterizedType) genericTypeFieldValue).getRawType());

        // The 'typeClass' field should be the raw class of the generic type (i.e., List)
        Object genericTypeClassFieldValue = typeClassField.get(jsonValue);
        assertEquals("The 'typeClass' field should be the raw class List", List.class, genericTypeClassFieldValue);

        // --------------------------------------------------------------------
        // 3) Verify that repeated calls with the same type reuse the cached class
        // --------------------------------------------------------------------
        // Capture the current 'typeClass' reference
        Object before = genericTypeClassFieldValue;

        // Call setType again with the same generic type
        jsonValue.setType(genericListType);

        // The reference should be identical, proving the cache was used
        Object after = typeClassField.get(jsonValue);
        assertSame("Repeated setType with the same Type should reuse the cached Class instance", before, after);
    }
}
