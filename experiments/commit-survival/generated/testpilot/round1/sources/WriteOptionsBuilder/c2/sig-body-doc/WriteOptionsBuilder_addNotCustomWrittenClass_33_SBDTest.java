package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SBDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a dummy class to add
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy {}

        // Act: add the dummy class to the not‑custom‑written list
        builder.addNotCustomWrittenClass(Dummy.class);

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection again to obtain the notCustomWrittenClasses collection
        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Assert: the set contains the Dummy class we added
        assertNotNull("The notCustomWrittenClasses set should not be null", notCustomSet);
        assertTrue("The notCustomWrittenClasses set should contain the added class",
                notCustomSet.contains(Dummy.class));
    }
}
