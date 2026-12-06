package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addExcludedFields_44_SBTest {

    // Simple test classes used for the map keys
    private static class TestClassA { public int a; public int b; }
    private static class TestClassB { public String c; }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map of excluded field names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(TestClassA.class, Arrays.asList("a", "b"));
        excludedMap.put(TestClassB.class, Collections.singleton("c"));

        // Act – add the map to the builder
        builder.addExcludedFields(excludedMap);

        // Assert – use reflection to inspect the builder's internal state
        Field field = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internal = (Map<Class<?>, Collection<String>>) field.get(builder);

        assertNotNull("Internal excludedFields map should not be null", internal);
        assertEquals("There should be two entries in the internal map", 2, internal.size());

        assertTrue("Map should contain TestClassA key", internal.containsKey(TestClassA.class));
        assertTrue("Map should contain TestClassB key", internal.containsKey(TestClassB.class));

        assertThat("Fields for TestClassA should match", internal.get(TestClassA.class), containsInAnyOrder("a", "b"));
        assertThat("Fields for TestClassB should match", internal.get(TestClassB.class), contains("c"));
    }
}
