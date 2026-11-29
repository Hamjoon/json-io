package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_13_STest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class to the not‑custom‑reader list and capture the returned builder
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and verify the internal set contains the added class
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        Set<Class<?>> notCustomSet = getNotCustomReaderClassesViaReflection(options);
        assertNotNull("The not‑custom‑reader class set should be initialized", notCustomSet);
        assertTrue("The set should contain the class added via addNotCustomReaderClass",
                notCustomSet.contains(String.class));
    }

    /**
     * Uses reflection to obtain the {@code notCustomReaderClasses} set from a {@link ReadOptions}
     * instance. This avoids a direct dependency on a getter that may not exist in the
     * library version under test.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomReaderClassesViaReflection(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("notCustomReaderClasses");
            field.setAccessible(true);
            return (Set<Class<?>>) field.get(options);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Field 'notCustomReaderClasses' not found in ReadOptions", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access field 'notCustomReaderClasses' in ReadOptions", e);
        }
    }
}
