package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedFields(Map)}.
 */
public class WriteOptionsBuilder_addIncludedFields_37_SBTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // ----- arrange -------------------------------------------------------
        // simple POJO with three public fields
        class Sample {
            public int a;
            public int b;
            public int c;
        }

        Map<Class<?>, Collection<String>> input = new HashMap<>();
        input.put(Sample.class, Arrays.asList("a", "c"));

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ----- act -----------------------------------------------------------
        builder.addIncludedFields(input);

        // ----- reflect internal state ----------------------------------------
        // WriteOptionsBuilder holds a private WriteOptions instance called "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // WriteOptions holds a private Map<Class<?>, Collection<String>> called "includedFields"
        Field incField = options.getClass().getDeclaredField("includedFields");
        incField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> includedMap =
                (Map<Class<?>, Collection<String>>) incField.get(options);

        // ----- assert --------------------------------------------------------
        assertNotNull("The internal includedFields map must not be null", includedMap);
        assertTrue("The map should contain an entry for Sample.class", includedMap.containsKey(Sample.class));

        Collection<String> fields = includedMap.get(Sample.class);
        assertThat("The fields for Sample.class should be exactly 'a' and 'c'",
                fields, Matchers.containsInAnyOrder("a", "c"));
    }
}
