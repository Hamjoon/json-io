package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.regex.Pattern;

/**
 * Tests for {@link WriteOptionsBuilder#removeAliasTypeNamesMatching(String)}.
 */
public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_STest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange
        String pattern = "com\\.example\\..*";
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);

        // Assert – the method must be fluent
        assertSame("removeAliasTypeNamesMatching should return the same builder instance", builder, returned);

        // Assert – the pattern must be stored inside the builder.
        // The exact field name is not part of the public API, so we look for any
        // Collection field that now contains the supplied pattern (as a String or as a compiled Pattern).
        boolean patternFound = false;
        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                Object value = field.get(builder);
                if (value instanceof Collection) {
                    for (Object element : (Collection<?>) value) {
                        if (element instanceof String) {
                            if (pattern.equals(element)) {
                                patternFound = true;
                                break;
                            }
                        } else if (element instanceof Pattern) {
                            if (pattern.equals(((Pattern) element).pattern())) {
                                patternFound = true;
                                break;
                            }
                        }
                    }
                }
            }
            if (patternFound) {
                break;
            }
        }
        assertTrue("The pattern should be stored in a collection field of WriteOptionsBuilder", patternFound);
    }
}
