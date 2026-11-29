package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_30_SDTest {

    // Simple dummy class used as a key in the custom writer map
    private static class Dummy {}

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – first custom writer map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> map1 = new HashMap<>();
        map1.put(Dummy.class, writer1);

        // Act – set the first map
        builder.setCustomWrittenClasses(map1);

        // Assert – internal map reflects the first map (same instance)
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap1 = builder.getCustomWrittenClasses();
        assertThat("The internal map should be the same instance as the one supplied first",
                internalMap1, Matchers.sameInstance(map1));

        // Arrange – second custom writer map (different content)
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> map2 = new HashMap<>();
        map2.put(String.class, writer2); // use a different key to be sure it's a different map

        // Act – set the second map, which should replace the first
        builder.setCustomWrittenClasses(map2);

        // Assert – internal map now reflects the second map and no longer the first
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap2 = builder.getCustomWrittenClasses();
        assertThat("The internal map should be replaced by the second map",
                internalMap2, Matchers.sameInstance(map2));
        assertThat("The internal map should no longer be the first map",
                internalMap2, Matchers.not(Matchers.sameInstance(map1)));
    }
}
