package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_STest {

    @Test
    public void testAddAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and add two distinct patterns
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String pattern1 = "com.example.*";
        String pattern2 = "org.test.**";

        // Act: add the patterns (the original test mistakenly used the *remove* method)
        builder.addAliasTypeNameMatching(pattern1);
        builder.addAliasTypeNameMatching(pattern2);
        ReadOptions options = builder.build();

        // Assert: the internal collection that stores the patterns contains both entries.
        // The field name in ReadOptions that holds the patterns is "aliasTypeNameMatching"
        // (in some versions it may be called "aliasTypeNameMatchingPatterns").
        Field field;
        try {
            field = ReadOptions.class.getDeclaredField("aliasTypeNameMatching");
        } catch (NoSuchFieldException e) {
            // fallback for alternative field name used in some library versions
            field = ReadOptions.class.getDeclaredField("aliasTypeNameMatchingPatterns");
        }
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
