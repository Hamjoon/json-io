package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Date;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonRef(Class)}.
 */
public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    @Test
    public void testAddPermanentNonRef() {
        // Arrange – create a builder and a class to register as permanent non‑reference
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> clazz = Date.class;

        // Act – add the class and build the WriteOptions instance
        builder.addPermanentNonRef(clazz);
        WriteOptions options = builder.build();

        // Assert – the internal permanent‑non‑ref collection must contain the class.
        // The collection is private, so we reach in via reflection.
        try {
            Field field = WriteOptions.class.getDeclaredField("permanentNonRef");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> permanentNonRefSet = (Set<Class<?>>) field.get(options);
            assertThat("The permanent non‑ref set should contain the added class",
                       permanentNonRefSet, Matchers.hasItem(clazz));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access permanentNonRef field via reflection: " + e);
        }
    }
}
