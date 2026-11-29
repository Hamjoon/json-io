package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Class, Collection)}.
 */
public class WriteOptionsBuilder_addExcludedFields_39_STest {

    /** Simple class used for testing excluded field handling. */
    public static class Sample {
        public int a;
        private String b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange: create a builder and a collection of field names to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> excluded = Arrays.asList("a", "b");

        // Act: add the excluded fields for Sample.class and build the options
        builder.addExcludedFields(Sample.class, excluded);
        WriteOptions options = builder.build();

        // Assert: the internal excludedFields map contains the expected entry
        // (use reflection because WriteOptions does not expose a public accessor)
        Field mapField = options.getClass().getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        assertTrue("Excluded map should contain the Sample class key", excludedMap.containsKey(Sample.class));
        Set<String> actualSet = excludedMap.get(Sample.class);
        assertThat("Excluded fields for Sample should match the supplied collection",
                actualSet, Matchers.containsInAnyOrder("a", "b"));
    }
}
