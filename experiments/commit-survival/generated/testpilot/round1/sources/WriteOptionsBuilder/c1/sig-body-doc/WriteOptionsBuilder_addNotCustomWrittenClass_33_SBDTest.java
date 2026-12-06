package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SBDTest {

    @Test
    public void testAddNotCustomWrittenClass() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class to the not‑custom‑written list
        builder.addNotCustomWrittenClass(String.class);

        // Build the WriteOptions instance that holds the internal state
        WriteOptions options = builder.build();

        // Assert: the internal Set should contain the class we added.
        try {
            Field field = options.getClass().getDeclaredField("notCustomWrittenClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);
            assertThat("The not‑custom written classes set should contain String.class",
                       notCustomSet, Matchers.hasItem(String.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access notCustomWrittenClasses field via reflection: " + e);
        }
    }
}
