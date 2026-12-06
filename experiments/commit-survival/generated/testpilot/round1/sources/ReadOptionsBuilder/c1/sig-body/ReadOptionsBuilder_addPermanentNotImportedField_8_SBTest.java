package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNotImportedField(Class, String)}.
 */
public class ReadOptionsBuilder_addPermanentNotImportedField_8_SBTest {

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Arrange: obtain the internal map and ensure a clean state for the test class
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Set<String>> baseMap =
                (ConcurrentHashMap<Class<?>, Set<String>>) mapField.get(null);
        Class<?> testClass = Dummy.class;
        baseMap.remove(testClass); // clear any previous entries for a deterministic test

        // Act: add several fields, including a duplicate, to the same class
        ReadOptionsBuilder.addPermanentNotImportedField(testClass, "fieldOne");
        ReadOptionsBuilder.addPermanentNotImportedField(testClass, "fieldTwo");
        ReadOptionsBuilder.addPermanentNotImportedField(testClass, "fieldOne"); // duplicate

        // Assert: the internal map contains a set for the class with exactly the distinct fields added
        Set<String> fields = baseMap.get(testClass);
        assertNotNull("The set of not‑imported fields should have been created for the class", fields);
        assertThat("The set should contain exactly the added field names (order irrelevant)",
                fields, Matchers.containsInAnyOrder("fieldOne", "fieldTwo"));
        assertEquals("Duplicate additions must not increase the set size", 2, fields.size());
    }

    /** Simple dummy class used solely for testing the builder's internal bookkeeping. */
    private static class Dummy {}
}
