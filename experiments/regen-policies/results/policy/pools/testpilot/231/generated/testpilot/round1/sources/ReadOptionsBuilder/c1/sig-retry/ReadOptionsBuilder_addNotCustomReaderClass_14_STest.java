package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_STest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> testClass = Integer.class;

        // Act
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(testClass);

        // Assert – the builder should be returned for fluent usage
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Build the ReadOptions instance so we can inspect its internal state
        ReadOptions options = builder.build();

        // Assert – the internal set of not‑custom‑reader classes must contain the added class
        Field field = options.getClass().getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);
        assertTrue("The not‑custom‑reader set should contain the class that was added",
                notCustomSet.contains(testClass));
    }
}
