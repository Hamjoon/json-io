package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_STest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and add two distinct patterns
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String pattern1 = "com.example.*";
        String pattern2 = "org.test.**";

        // Act: invoke the method under test
        builder.removeAliasTypeNameMatching(pattern1);
        builder.removeAliasTypeNameMatching(pattern2);
        ReadOptions options = builder.build();

        // Assert: the internal collection that stores the patterns contains both entries
        // The field name in ReadOptions that holds the patterns is "aliasTypeNameMatching".
        // Use reflection to access it (it is private).
        Field field = ReadOptions.class.getDeclaredField("aliasTypeNameMatching");
        field.setAccessible(true);
        Object raw = field.get(options);
        assertNotNull("aliasTypeNameMatching collection should not be null", raw);
        assertTrue("aliasTypeNameMatching should be a Collection", raw instanceof Collection);

        @SuppressWarnings("unchecked")
        Collection<String> patterns = (Collection<String>) raw;
        assertEquals("There should be exactly two patterns stored", 2, patterns.size());
        assertTrue("Pattern1 should be stored", patterns.contains(pattern1));
        assertTrue("Pattern2 should be stored", patterns.contains(pattern2));
    }
}
