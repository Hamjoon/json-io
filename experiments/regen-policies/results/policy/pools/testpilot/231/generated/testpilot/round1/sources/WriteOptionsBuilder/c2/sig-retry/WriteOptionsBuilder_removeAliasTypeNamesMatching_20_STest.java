package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_STest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange
        // Use the public constructor (the static builder() method does not exist in this version)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String pattern = "com\\.example\\..*";

        // Act
        builder.removeAliasTypeNamesMatching(pattern);

        // Use reflection to inspect the private field that stores the patterns.
        Field field = WriteOptionsBuilder.class.getDeclaredField("removeAliasTypeNamesMatching");
        field.setAccessible(true);
        Object raw = field.get(builder);

        // Assert that the field is a collection containing the supplied pattern.
        assertTrue("Expected a Collection field", raw instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<Object> collection = (Collection<Object>) raw;
        assertEquals("Exactly one pattern should be stored", 1, collection.size());

        Object element = collection.iterator().next();
        if (element instanceof String) {
            assertEquals("Stored pattern string should match", pattern, element);
        } else if (element instanceof Pattern) {
            assertEquals("Stored pattern regex should match", pattern, ((Pattern) element).pattern());
        } else {
            fail("Unexpected element type in removeAliasTypeNamesMatching collection: " + element.getClass());
        }
    }
}
