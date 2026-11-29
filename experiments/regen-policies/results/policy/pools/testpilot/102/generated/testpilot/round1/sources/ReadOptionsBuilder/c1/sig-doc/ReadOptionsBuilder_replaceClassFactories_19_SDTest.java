package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a custom map of Class → ClassFactory instances
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.ClassFactory> customFactories = new HashMap<>();
        customFactories.put(Throwable.class, new ThrowableFactory());
        customFactories.put(Enum.class, new EnumClassFactory());

        // -----------------------------------------------------------------
        // Act – build a ReadOptionsBuilder and replace its factories map
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.replaceClassFactories(customFactories);

        // The method is documented to return the same builder for chaining
        assertSame("replaceClassFactories should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Assert – the internal map must be exactly the one we supplied
        // -----------------------------------------------------------------
        // The field that holds the factories is private; use reflection to inspect it.
        java.lang.reflect.Field factoriesField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> internalMap =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(builder);

        // The internal map should be the same object we passed in (replace semantics)
        assertSame("Internal factories map should be the exact map supplied to replaceClassFactories",
                customFactories, internalMap);

        // Additionally, verify the content matches expectations
        assertEquals("Internal factories map should contain exactly the custom entries",
                customFactories, internalMap);
    }
}
