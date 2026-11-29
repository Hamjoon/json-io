package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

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

        // ----- obtain the internal WriteOptions instance --------------------
        // WriteOptionsBuilder holds a private WriteOptions instance called "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // ----- retrieve the includedFields map -------------------------------
        // The field name may differ between library versions; try a getter first,
        // then fall back to the private field "includedFields".
        Map<Class<?>, Collection<String>> includedMap = null;

        // 1) Try a public/protected getter if it exists
        try {
            Method getter = options.getClass().getDeclaredMethod("getIncludedFields");
            getter.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Collection<String>> map = (Map<Class<?>, Collection<String>>) getter.invoke(options);
            includedMap = map;
        } catch (NoSuchMethodException ignored) {
            // ignore – we will try the field directly
        }

        // 2) If no getter, access the private field (name may be "includedFields")
        if (includedMap == null) {
            Field incField = options.getClass().getDeclaredField("includedFields");
            incField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Collection<String>> map = (Map<Class<?>, Collection<String>>) incField.get(options);
            includedMap = map;
        }

        // ----- assert --------------------------------------------------------
        assertNotNull("The internal includedFields map must not be null", includedMap);
        assertTrue("The map should contain an entry for Sample.class", includedMap.containsKey(Sample.class));

        Collection<String> fields = includedMap.get(Sample.class);
        assertThat("The fields for Sample.class should be exactly 'a' and 'c'",
                fields, Matchers.containsInAnyOrder("a", "c"));
    }
}
