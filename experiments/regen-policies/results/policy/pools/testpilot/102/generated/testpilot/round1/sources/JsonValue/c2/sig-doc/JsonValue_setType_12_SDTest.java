package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SDTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange – create a JsonValue instance (value can be anything, here we use an empty list)
        List<String> original = new ArrayList<>();
        JsonValue jsonValue = new JsonValue(original, null, null, null, null, null, null, null, null, null, null, null);

        // Use reflection to obtain the private 'type' field inside JsonValue
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Act – set the type to List.class
        Type listType = List.class;
        jsonValue.setType(listType);

        // Assert – the internal 'type' field must now hold List.class
        assertEquals("JsonValue.type should be set to the supplied type", listType, typeField.get(jsonValue));

        // Act – set the type to a different type (ArrayList.class)
        Type arrayListType = ArrayList.class;
        jsonValue.setType(arrayListType);

        // Assert – the internal field must reflect the new type
        assertEquals("JsonValue.type should be updated when a new type is supplied", arrayListType, typeField.get(jsonValue));

        // Act – set the type back to null
        jsonValue.setType(null);

        // Assert – the internal field should now be null
        assertNull("JsonValue.type should be null after setting a null type", typeField.get(jsonValue));
    }
}
