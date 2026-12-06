package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SDTest {

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – add a class to the permanent‑non‑reference list
        builder.addPermanentNonRef(String.class);

        // Assert – the internal collection now contains the class
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentNonRefClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(builder);

        assertNotNull("The permanent non‑ref collection should be instantiated", permanentSet);
        assertTrue("The collection must contain the class that was added",
                permanentSet.contains(String.class));
    }
}
