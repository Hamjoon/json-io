package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_8_SBDTest {

    // Simple class used only for testing the registration of a permanent not‑imported field.
    private static class TestClass {
        public String dummyField;
    }

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the private static map that stores the permanent not‑imported fields.
        //    The field name is taken from the source comment: BASE_NOT_IMPORTED_FIELDS.
        // --------------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseNotImportedFields =
                (Map<Class<?>, Set<String>>) mapField.get(null);

        // --------------------------------------------------------------------
        // 2. Ensure a clean state for the test class – remove any previous entry.
        // --------------------------------------------------------------------
        baseNotImportedFields.remove(TestClass.class);

        // --------------------------------------------------------------------
        // 3. Call the method under test.
        // --------------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(TestClass.class, "dummyField");

        // --------------------------------------------------------------------
        // 4. Verify that the map now contains an entry for TestClass and that the
        //    set includes the field name we added.
        // --------------------------------------------------------------------
        assertTrue("BASE_NOT_IMPORTED_FIELDS should contain the test class after registration",
                baseNotImportedFields.containsKey(TestClass.class));

        Set<String> fields = baseNotImportedFields.get(TestClass.class);
        assertNotNull("The set of fields for the test class must not be null", fields);
        assertTrue("The set should contain the registered field name",
                fields.contains("dummyField"));

        // --------------------------------------------------------------------
        // 5. Adding a second field for the same class should augment the same set.
        // --------------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(TestClass.class, "anotherField");
        assertEquals("The set should now contain exactly two field names",
                2, fields.size());
        assertTrue("The set should contain the second field name",
                fields.contains("anotherField"));
    }
}
