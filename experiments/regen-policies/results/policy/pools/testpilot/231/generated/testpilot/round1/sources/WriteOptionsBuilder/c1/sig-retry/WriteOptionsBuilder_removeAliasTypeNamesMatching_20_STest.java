package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_STest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("java.util.*");

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("removeAliasTypeNamesMatching should return the same builder instance", builder, returned);

        // Assert 2: the internal collection that stores the patterns now contains the supplied pattern
        // The actual field name in WriteOptionsBuilder is "removeAliasTypeNamesMatchingPatterns"
        Field patternField = WriteOptionsBuilder.class.getDeclaredField("removeAliasTypeNamesMatchingPatterns");
        patternField.setAccessible(true);
        Object fieldValue = patternField.get(builder);

        assertNotNull("Internal pattern collection must not be null", fieldValue);
        assertTrue("Internal pattern collection should be a Collection", fieldValue instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<String> patterns = (Collection<String>) fieldValue;
        assertTrue("Pattern collection must contain the added pattern", patterns.contains("java.util.*"));
    }
}
