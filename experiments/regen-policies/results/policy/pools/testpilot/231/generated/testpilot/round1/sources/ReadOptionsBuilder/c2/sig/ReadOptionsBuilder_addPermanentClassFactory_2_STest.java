package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    // A simple dummy class to use as the source class for the factory registration
    private static class Dummy {}

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.ClassFactory factory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act
        builder.addPermanentClassFactory(Dummy.class, factory);

        // Use reflection to obtain the private map that stores permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentClassFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(builder);

        // Assert
        assertNotNull("The permanentClassFactories map should not be null", map);
        assertTrue("The map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The factory stored in the map should be the same instance that was added",
                factory, map.get(Dummy.class));
    }
}
