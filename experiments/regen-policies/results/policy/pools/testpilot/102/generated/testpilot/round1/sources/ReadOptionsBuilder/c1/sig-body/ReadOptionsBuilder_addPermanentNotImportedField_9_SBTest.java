package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBTest {

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Arrange: pick a class and field name
        Class<?> targetClass = String.class;
        String fieldName1 = "myTestField1";
        String fieldName2 = "myTestField2";

        // Use reflection to obtain the private static map that stores the data
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure the map is clean for the target class before the test
        baseMap.remove(targetClass);

        // Act: add a field name
        ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName1);

        // Assert: the map now contains the class and the field name
        assertTrue("Map should contain the target class after first addition", baseMap.containsKey(targetClass));
        Set<String> fieldsSet = baseMap.get(targetClass);
        assertNotNull("Field set for the target class should not be null", fieldsSet);
        assertTrue("Field set should contain the first added field name", fieldsSet.contains(fieldName1));
        assertEquals("Field set should contain exactly one entry after first addition", 1, fieldsSet.size());

        // Act: add a second field name for the same class
        ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName2);

        // Assert: the same set now contains both field names
        assertTrue("Field set should still contain the target class", baseMap.containsKey(targetClass));
        Set<String> updatedSet = baseMap.get(targetClass);
        assertNotNull("Updated field set should not be null", updatedSet);
        assertTrue("Field set should contain the first field name after second addition", updatedSet.contains(fieldName1));
        assertTrue("Field set should contain the second field name after second addition", updatedSet.contains(fieldName2));
        assertEquals("Field set should contain exactly two entries after second addition", 2, updatedSet.size());
    }
}
