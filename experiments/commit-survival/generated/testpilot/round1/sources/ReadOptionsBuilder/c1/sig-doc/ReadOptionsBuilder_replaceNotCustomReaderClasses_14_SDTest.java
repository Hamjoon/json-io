package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_SDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Arrange – create a builder and pre‑populate it with a class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The builder has an “addNotCustomReaderClass” method in the library; if it does not exist,
        // the test still works because we later replace the whole collection.
        try {
            builder.addNotCustomReaderClass(String.class);
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // ignore – we will verify replacement via reflection anyway
        }

        // Act – replace the internal collection with a new one
        Collection<Class<?>> replacement = Arrays.asList(Integer.class, Double.class);
        builder.replaceNotCustomReaderClasses(replacement);

        // Assert – the internal collection now contains exactly the replacement classes
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSet = (Set<Class<?>>) field.get(builder);

        assertNotNull("Internal set should not be null", internalSet);
        assertEquals("Internal set should contain exactly the replacement classes", 2, internalSet.size());
        assertTrue("Internal set should contain Integer.class", internalSet.contains(Integer.class));
        assertTrue("Internal set should contain Double.class", internalSet.contains(Double.class));
        assertFalse("Internal set should no longer contain String.class", internalSet.contains(String.class));
    }
}
