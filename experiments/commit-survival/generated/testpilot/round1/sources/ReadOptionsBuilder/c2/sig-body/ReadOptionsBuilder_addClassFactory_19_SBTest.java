package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_19_SBTest {

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> targetClass = String.class; // any class to associate a factory with
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory mockFactory = (JsonReader.ClassFactory) org.mockito.Mockito.mock(JsonReader.ClassFactory.class);

        // Act
        builder.addClassFactory(targetClass, mockFactory);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object holds a private map called 'classFactoryMap'
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap = (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Assert
        assertNotNull("classFactoryMap should not be null", classFactoryMap);
        assertTrue("classFactoryMap should contain the target class as a key", classFactoryMap.containsKey(targetClass));
        assertSame("The stored factory should be the same instance that was added", mockFactory, classFactoryMap.get(targetClass));
    }
}
