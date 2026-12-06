package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBTest {

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange – a dummy class and a mock factory
        class DummyClass {}
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);

        // Use reflection to obtain the private static map that stores permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> baseFactories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Ensure the map does not already contain our dummy entry
        assertFalse("Pre‑condition failed: map already contains DummyClass",
                baseFactories.containsKey(DummyClass.class));

        int sizeBefore = baseFactories.size();

        // Act – add the permanent factory
        ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, mockFactory);

        // Assert – the map now contains the entry and size increased by one
        assertTrue("Factory was not added to BASE_CLASS_FACTORIES", baseFactories.containsKey(DummyClass.class));
        assertEquals("Factory value does not match the one supplied", mockFactory, baseFactories.get(DummyClass.class));
        assertEquals("Map size should have increased by one", sizeBefore + 1, baseFactories.size());
    }
}
