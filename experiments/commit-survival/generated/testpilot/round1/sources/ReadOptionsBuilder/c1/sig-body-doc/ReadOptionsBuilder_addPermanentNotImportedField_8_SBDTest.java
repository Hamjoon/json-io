package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_8_SBDTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Obtain the private static BASE_NOT_IMPORTED_FIELDS map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseNotImportedFields =
                (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the Dummy class
        baseNotImportedFields.remove(Dummy.class);

        // Call the method under test
        ReadOptionsBuilder.addPermanentNotImportedField(Dummy.class, "excludedField");

        // Verify that the map now contains an entry for Dummy.class
        assertTrue("BASE_NOT_IMPORTED_FIELDS should contain Dummy class",
                baseNotImportedFields.containsKey(Dummy.class));

        // Verify that the set for Dummy.class contains the field name we added
        Set<String> fields = baseNotImportedFields.get(Dummy.class);
        assertNotNull("Field set for Dummy should not be null", fields);
        assertTrue("Field set should contain 'excludedField'",
                fields.contains("excludedField"));

        // Add a second field and verify it is added to the same set
        ReadOptionsBuilder.addPermanentNotImportedField(Dummy.class, "secondField");
        assertEquals("Field set should now contain exactly two entries",
                2, fields.size());
        assertTrue("Field set should contain 'secondField'",
                fields.contains("secondField"));
    }
}
