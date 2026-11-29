package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_STest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("com\\.example\\..*");

        // Assert – the builder should be returned for fluent usage
        assertSame("Method should return the same builder instance", builder, returned);

        // Assert – the internal collection that stores the patterns must contain the supplied pattern
        // The field name in the current implementation is "removeAliasTypeNamesMatching"
        Field patternField = WriteOptionsBuilder.class.getDeclaredField("removeAliasTypeNamesMatching");
        patternField.setAccessible(true);
        Object fieldValue = patternField.get(builder);

        assertNotNull("Internal pattern collection must not be null", fieldValue);
        assertTrue("Internal pattern collection must be a Collection", fieldValue instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<String> patterns = (Collection<String>) fieldValue;
        assertTrue("Pattern collection must contain the supplied regex", patterns.contains("com\\.example\\..*"));
    }
}
