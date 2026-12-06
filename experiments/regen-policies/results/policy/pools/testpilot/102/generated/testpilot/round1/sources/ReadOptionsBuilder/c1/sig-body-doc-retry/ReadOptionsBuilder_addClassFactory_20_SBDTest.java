package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SBDTest {

    // a simple class used only for the test
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // arrange – create a dummy factory that just returns a new Dummy instance
        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(Class<?> type, JsonReader jsonReader) {
                return new Dummy();
            }
        };

        // act – add the factory to the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(Dummy.class, factory);

        // use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // the options object holds a private map called 'classFactoryMap'
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // assert – the map must contain the entry we added
        assertNotNull("classFactoryMap should not be null", classFactoryMap);
        assertTrue("classFactoryMap should contain Dummy.class as a key",
                classFactoryMap.containsKey(Dummy.class));
        assertSame("The stored factory must be the same instance that was added",
                factory, classFactoryMap.get(Dummy.class));
    }
}
