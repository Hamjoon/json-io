package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_41_SBDTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // ----- arrange -------------------------------------------------------
        class A { public int x; public String y; }
        class B { public double z; }

        Map<Class<?>, Collection<String>> input = new HashMap<>();
        input.put(A.class, Arrays.asList("x", "y"));
        input.put(B.class, Collections.singleton("z"));

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ----- act -----------------------------------------------------------
        builder.addIncludedFields(input);

        // ----- reflect to obtain the internal map ---------------------------
        Field internalMapField;
        try {
            internalMapField = WriteOptionsBuilder.class.getDeclaredField("includedFieldNames");
        } catch (NoSuchFieldException e) {
            // fallback to an alternative name used in some versions
            internalMapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        }
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internal = (Map<Class<?>, Collection<String>>) internalMapField.get(builder);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Internal map should not be null", internal);
        assertEquals("Internal map should contain two entries", 2, internal.size());

        assertThat("Fields for class A should be present",
                internal.get(A.class), containsInAnyOrder("x", "y"));
        assertThat("Fields for class B should be present",
                internal.get(B.class), contains("z"));
    }
}
