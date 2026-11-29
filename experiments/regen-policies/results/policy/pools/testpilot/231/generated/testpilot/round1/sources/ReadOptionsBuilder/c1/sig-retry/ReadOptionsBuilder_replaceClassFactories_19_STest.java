package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#replaceClassFactories(Map)}.
 */
public class ReadOptionsBuilder_replaceClassFactories_19_STest {

    @Test
    public void testReplaceClassFactories() {
        // Arrange – create a builder with the default factories
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the builder starts with at least one default factory
        ReadOptions initialOptions = builder.build();
        assertTrue("Builder should contain default factories before replacement",
                initialOptions.getClassFactoryMap().size() > 0);

        // Create a new map containing a single mock factory for String.class
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> replacement = new HashMap<>();
        replacement.put(String.class, mockFactory);

        // Act – replace the factories
        builder.replaceClassFactories(replacement);

        // Assert – the built ReadOptions should now contain exactly the replacement map
        ReadOptions afterReplace = builder.build();
        Map<Class<?>, JsonReader.ClassFactory> result = afterReplace.getClassFactoryMap();

        assertEquals("After replacement there should be exactly one factory", 1, result.size());
        assertSame("The factory for String.class should be the mock we supplied",
                mockFactory, result.get(String.class));
    }
}
