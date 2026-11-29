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
public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBDTest {

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – obtain the private static map that stores the permanent
        // not‑imported fields and clear it so the test starts from a clean state.
        // --------------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseMap = (Map<Class<?>, Set<String>>) mapField.get(null);
        baseMap.clear();

        // --------------------------------------------------------------------
        // Act – add fields for two different classes, including a duplicate add.
        // --------------------------------------------------------------------
        String fieldForString = "ignoredStringField";
        String fieldForInteger = "ignoredIntegerField";

        ReadOptionsBuilder.addPermanentNotImportedField(String.class, fieldForString);
        // duplicate add – should not create a second entry
        ReadOptionsBuilder.addPermanentNotImportedField(String.class, fieldForString);
        ReadOptionsBuilder.addPermanentNotImportedField(Integer.class, fieldForInteger);

        // --------------------------------------------------------------------
        // Assert – verify the internal map reflects the additions correctly.
        // --------------------------------------------------------------------
        // The map must contain exactly two keys.
        assertThat("Map should contain two classes", baseMap.keySet(), containsInAnyOrder(String.class, Integer.class));

        // Verify the set for String.class
        Set<String> stringSet = baseMap.get(String.class);
        assertNotNull("Set for String.class should not be null", stringSet);
        assertThat("String.class set should contain the field name", stringSet, contains(fieldForString));
        assertEquals("String.class set should contain exactly one entry", 1, stringSet.size());

        // Verify the set for Integer.class
        Set<String> integerSet = baseMap.get(Integer.class);
        assertNotNull("Set for Integer.class should not be null", integerSet);
        assertThat("Integer.class set should contain the field name", integerSet, contains(fieldForInteger));
        assertEquals("Integer.class set should contain exactly one entry", 1, integerSet.size());
    }
}
