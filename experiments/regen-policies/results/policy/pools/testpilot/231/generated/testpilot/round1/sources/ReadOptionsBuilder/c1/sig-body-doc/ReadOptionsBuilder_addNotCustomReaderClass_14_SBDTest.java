package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addNotCustomReaderClass(Class)}.
 */
public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange – create a builder and add a class to the not‑custom list
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(Integer.class);

        // Act – obtain the internal ReadOptions instance via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);
        assertNotNull("ReadOptions instance should not be null", readOptions);

        // Assert – the notCustomReadClasses set contains the class we added
        Field notCustomSetField = readOptions.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(readOptions);
        assertNotNull("notCustomReadClasses set should not be null", notCustomSet);
        assertThat("Set should contain Integer.class", notCustomSet, Matchers.hasItem(Integer.class));
    }
}
