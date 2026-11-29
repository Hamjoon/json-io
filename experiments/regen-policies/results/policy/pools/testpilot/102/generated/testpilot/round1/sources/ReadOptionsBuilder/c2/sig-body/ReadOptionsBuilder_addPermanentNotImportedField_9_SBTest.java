package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNotImportedField(Class, String)}.
 */
public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBTest {

    // Simple test class used as a key in the internal map.
    private static class DummyClass {}

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // --------------------------------------------------------------------
        // Obtain the private static map BASE_NOT_IMPORTED_FIELDS via reflection.
        // --------------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the test.
        baseMap.clear();

        // --------------------------------------------------------------------
        // 1. Add a single field and verify it appears in the map.
        // --------------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(DummyClass.class, "firstField");

        Set<String> fieldsForDummy = baseMap.get(DummyClass.class);
        assertNotNull("Map should contain an entry for DummyClass after first addition", fieldsForDummy);
        assertThat(fieldsForDummy, hasItem("firstField"));
        assertEquals("Only one field should be present after first addition", 1, fieldsForDummy.size());

        // --------------------------------------------------------------------
        // 2. Add a second distinct field and verify both are present.
        // --------------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(DummyClass.class, "secondField");

        fieldsForDummy = baseMap.get(DummyClass.class);
        assertNotNull("Map entry for DummyClass should still exist after second addition", fieldsForDummy);
        assertThat(fieldsForDummy, hasItems("firstField", "secondField"));
        assertEquals("Two distinct fields should be present after second addition", 2, fieldsForDummy.size());

        // --------------------------------------------------------------------
        // 3. Add a duplicate field name and verify the set size does not increase.
        // --------------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(DummyClass.class, "firstField");

        fieldsForDummy = baseMap.get(DummyClass.class);
        assertNotNull("Map entry for DummyClass should still exist after duplicate addition", fieldsForDummy);
        assertThat(fieldsForDummy, hasItems("firstField", "secondField"));
        assertEquals("Duplicate addition should not increase set size", 2, fieldsForDummy.size());

        // --------------------------------------------------------------------
        // 4. Add a field for a different class and verify isolation.
        // --------------------------------------------------------------------
        class AnotherDummy {}
        ReadOptionsBuilder.addPermanentNotImportedField(AnotherDummy.class, "onlyField");

        Set<String> fieldsForAnother = baseMap.get(AnotherDummy.class);
        assertNotNull("Map should contain an entry for AnotherDummy", fieldsForAnother);
        assertThat(fieldsForAnother, hasItem("onlyField"));
        assertEquals("Only one field should be present for AnotherDummy", 1, fieldsForAnother.size());

        // Ensure DummyClass entry is unchanged.
        fieldsForDummy = baseMap.get(DummyClass.class);
        assertThat(fieldsForDummy, hasItems("firstField", "secondField"));
        assertEquals("DummyClass entry should remain unchanged after adding another class", 2, fieldsForDummy.size());
    }
}
