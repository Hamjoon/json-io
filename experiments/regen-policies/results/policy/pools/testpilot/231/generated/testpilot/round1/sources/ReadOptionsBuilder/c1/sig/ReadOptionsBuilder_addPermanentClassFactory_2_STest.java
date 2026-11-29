package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    /** Simple dummy class used as the key for the factory registration. */
    public static class Dummy {}

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange – create a mock factory and a fresh builder
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – register the factory as a permanent class factory
        builder.addPermanentClassFactory(Dummy.class, mockFactory);

        // Use reflection to obtain the private map that stores permanent factories
        Field permMapField = ReadOptionsBuilder.class.getDeclaredField("permanentClassFactories");
        permMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> permMap =
                (Map<Class<?>, JsonReader.ClassFactory>) permMapField.get(builder);

        // Assert – the map must contain the entry we added
        assertNotNull("Permanent factories map should not be null", permMap);
        assertTrue("Map should contain the Dummy class as a key", permMap.containsKey(Dummy.class));
        assertSame("Factory stored in the map must be the mock we supplied",
                mockFactory, permMap.get(Dummy.class));

        // Additionally, verify that the factory is visible after building the ReadOptions
        ReadOptions options = builder.build();
        // The ReadOptions class also holds a permanent map; reflect into it as well
        Field optsPermMapField = ReadOptions.class.getDeclaredField("permanentClassFactories");
        optsPermMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> optsPermMap =
                (Map<Class<?>, JsonReader.ClassFactory>) optsPermMapField.get(options);

        assertTrue("ReadOptions must contain the Dummy class as a permanent factory",
                optsPermMap.containsKey(Dummy.class));
        assertSame("ReadOptions must return the same factory instance",
                mockFactory, optsPermMap.get(Dummy.class));
    }
}
