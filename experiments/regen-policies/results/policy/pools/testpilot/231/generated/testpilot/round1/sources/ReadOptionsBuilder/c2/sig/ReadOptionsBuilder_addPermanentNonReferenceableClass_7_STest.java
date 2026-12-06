package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Arrange: create a builder and add a class to the permanent non‑referenceable list
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentNonReferenceableClass(String.class);

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Assert: the internal set of permanent non‑referenceable classes contains String.class
        try {
            Field field = options.getClass().getDeclaredField("permanentNonReferenceableClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(options);
            assertNotNull("The permanentNonReferenceableClasses set should be initialized", permanentSet);
            assertThat("The set should contain the class added via the builder",
                       permanentSet, Matchers.hasItem(String.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access permanentNonReferenceableClasses via reflection: " + e);
        }
    }
}
