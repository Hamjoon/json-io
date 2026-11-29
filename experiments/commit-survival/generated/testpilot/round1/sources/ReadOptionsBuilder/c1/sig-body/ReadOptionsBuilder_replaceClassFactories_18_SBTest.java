package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_replaceClassFactories_18_SBTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Arrange – create a builder and set an initial factory map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.ClassFactory stringFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> initialMap = new HashMap<>();
        initialMap.put(String.class, stringFactory);
        builder.replaceClassFactories(initialMap);

        // Verify that the internal map contains the initial entry
        Map<Class<?>, JsonReader.ClassFactory> internalMap = getInternalFactoryMap(builder);
        assertEquals("Initial map should contain one entry", 1, internalMap.size());
        assertSame("Initial factory should be stored", stringFactory, internalMap.get(String.class));

        // Act – replace with a new map containing different factories
        JsonReader.ClassFactory integerFactory = mock(JsonReader.ClassFactory.class);
        JsonReader.ClassFactory doubleFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> newMap = new HashMap<>();
        newMap.put(Integer.class, integerFactory);
        newMap.put(Double.class, doubleFactory);
        builder.replaceClassFactories(newMap);

        // Assert – the internal map should now reflect only the new factories
        Map<Class<?>, JsonReader.ClassFactory> afterReplaceMap = getInternalFactoryMap(builder);
        assertEquals("After replace, map should contain exactly two entries", 2, afterReplaceMap.size());
        assertSame("Integer factory should be stored", integerFactory, afterReplaceMap.get(Integer.class));
        assertSame("Double factory should be stored", doubleFactory, afterReplaceMap.get(Double.class));
        assertNull("String factory should have been removed", afterReplaceMap.get(String.class));
    }

    /**
     * Uses reflection to obtain the private {@code classFactoryMap} from the builder's
     * internal {@code ReadOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, JsonReader.ClassFactory> getInternalFactoryMap(ReadOptionsBuilder builder) throws Exception {
        // ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object has a private field named "classFactoryMap"
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        return (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);
    }
}
