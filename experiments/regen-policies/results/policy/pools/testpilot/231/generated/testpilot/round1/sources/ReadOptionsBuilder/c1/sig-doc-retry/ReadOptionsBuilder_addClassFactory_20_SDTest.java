package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ClassFactory;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SDTest {

    /**
     * Simple class with a private no‑arg constructor. The JsonReader cannot instantiate it
     * via the default reflection path, so a custom {@link ClassFactory} is required.
     */
    public static class MyClass {
        public int value;

        private MyClass() { /* private constructor */ }
    }

    @Test
    public void testAddClassFactory() {
        // Create a ClassFactory that can instantiate MyClass despite its private constructor.
        ClassFactory myFactory = new ClassFactory() {
            @Override
            public Object newInstance(Class<?> clazz) {
                try {
                    java.lang.reflect.Constructor<?> ctor = clazz.getDeclaredConstructor();
                    ctor.setAccessible(true);
                    return ctor.newInstance();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // Build the ReadOptions with the custom factory registered for MyClass.
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(MyClass.class, myFactory);

        // JSON that represents an instance of MyClass with a populated field.
        String json = "{\"@type\":\"" + MyClass.class.getName() + "\",\"value\":42}";

        // Read the JSON using the options that contain the factory.
        ReadOptions options = builder.build();
        Object result = new JsonReader(options).read(json);

        // Verify that the result is an instance of MyClass and that the field was populated.
        assertTrue("Result should be an instance of MyClass", result instanceof MyClass);
        MyClass myObj = (MyClass) result;
        assertEquals("Field 'value' should be set to 42 by the JsonReader", 42, myObj.value);
    }
}
