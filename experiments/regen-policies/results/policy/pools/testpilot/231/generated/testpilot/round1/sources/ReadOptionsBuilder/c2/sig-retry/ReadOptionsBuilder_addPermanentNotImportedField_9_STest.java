package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_STest {

    // Simple class used for testing
    public static class DummyClass {
        public int someField;
    }

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static map that stores the permanent not‑imported fields.
        // In the current json‑io implementation the field is named
        // "PERMANENT_NOT_IMPORTED_FIELDS". If the implementation changes, this test
        // will fail, which is appropriate because the contract of the public API
        // (the static method) is being verified.
        // -----------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> permanentMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state before the test runs
        permanentMap.clear();

        // -----------------------------------------------------------------
        // 1. Add a single field and verify it is stored correctly.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(DummyClass.class, "someField");

        assertThat("Map should contain the test class after first addition",
                permanentMap, hasKey(DummyClass.class));

        Set<String> fieldsForDummy = permanentMap.get(DummyClass.class);
        assertNotNull("Field set for DummyClass must not be null", fieldsForDummy);
        assertThat("Field set should contain the added field name",
                fieldsForDummy, hasItem("someField"));
        assertEquals("Field set should contain exactly one entry", 1, fieldsForDummy.size());

        // -----------------------------------------------------------------
        // 2. Add another field for the same class and verify the set grows.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotImportedField(DummyClass.class, "anotherField");

        assertThat("Field set should now contain both field names",
                fieldsForDummy, containsInAnyOrder("someField", "anotherField"));
        assertEquals("Field set should contain exactly two entries", 2, fieldsForDummy.size());

        // -----------------------------------------------------------------
        // 3. Add a field for a different class and verify a new entry is created.
        // -----------------------------------------------------------------
        class OtherClass {}
        ReadOptionsBuilder.addPermanentNotImportedField(OtherClass.class, "x");

        assertThat("Map should now contain two distinct classes",
                permanentMap.keySet(), containsInAnyOrder(DummyClass.class, OtherClass.class));

        Set<String> fieldsForOther = permanentMap.get(OtherClass.class);
        assertNotNull("Field set for OtherClass must not be null", fieldsForOther);
        assertThat("OtherClass field set should contain the added field",
                fieldsForOther, hasItem("x"));
        assertEquals("OtherClass field set should contain exactly one entry", 1, fieldsForOther.size());

        // Clean up after ourselves to avoid side‑effects on other tests
        permanentMap.clear();
    }
}
