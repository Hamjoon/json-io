package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addClassFactory_19_SBTest {

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> targetClass = String.class;
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act
        ReadOptionsBuilder returned = builder.addClassFactory(targetClass, mockFactory);

        // Assert that the method returns the same builder (fluent API)
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, there is a private Map called 'classFactoryMap'
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify that the map contains exactly one entry and that it maps the target class to the mock factory
        assertThat("classFactoryMap should contain exactly one entry", classFactoryMap, Matchers.aMapWithSize(1));
        assertSame("The factory associated with the target class should be the mock we supplied",
                mockFactory, classFactoryMap.get(targetClass));
    }
}
