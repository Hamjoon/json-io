package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.After;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    // A simple dummy class to use as the source class for the factory registration
    private static class Dummy {}

    /**
     * After each test we clean the global factory map so that other tests are not affected.
     */
    @After
    public void cleanUp() throws Exception {
        // JsonReader holds a static map of permanent factories.  Remove the entry we added.
        Field mapField = JsonReader.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);
        map.remove(Dummy.class);
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.ClassFactory factory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act
        builder.addPermanentClassFactory(Dummy.class, factory);

        // Use reflection to obtain the private static map that stores permanent factories
        Field mapField = JsonReader.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null); // static field → null instance

        // Assert
        assertNotNull("The classFactories map should not be null", map);
        assertTrue("The map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The factory stored in the map should be the same instance that was added",
                factory, map.get(Dummy.class));
    }
}
