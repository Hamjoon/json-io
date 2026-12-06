package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_STest {

    @Test
    public void testAddPermanentNotCustomReadClass() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add a couple of classes, including a duplicate
        builder.addPermanentNotCustomReadClass(String.class);
        builder.addPermanentNotCustomReadClass(Integer.class);
        builder.addPermanentNotCustomReadClass(String.class); // duplicate, should be ignored

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert – the internal set must contain the added classes exactly once each
        // The method name in the current library version is getPermanentNotCustomReadClassSet()
        Set<Class<?>> notCustomSet = options.getPermanentNotCustomReadClassSet();

        assertNotNull("The permanent not‑custom read class set must not be null", notCustomSet);
        assertEquals("Exactly two distinct classes should be present", 2, notCustomSet.size());
        assertTrue("String.class should be present in the set", notCustomSet.contains(String.class));
        assertTrue("Integer.class should be present in the set", notCustomSet.contains(Integer.class));
    }
}
