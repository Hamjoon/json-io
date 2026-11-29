package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class ModifierMaskFilter_filter_1_STest {

    // Sample class with a variety of field modifiers
    private static class Sample {
        public int publicField;
        private int privateField;
        protected static int protectedStaticField;
        static int packageStaticField;
        final int finalField = 0;
        private static int privateStaticField;
    }

    @Test
    public void testFilter() throws Exception {
        // Mask that excludes any field that is PRIVATE or STATIC
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.STATIC);

        // Retrieve all declared fields of the Sample class
        Field[] fields = Sample.class.getDeclaredFields();

        // Verify each field against the expected outcome
        for (Field f : fields) {
            int mods = f.getModifiers();
            boolean expected = (mods & (Modifier.PRIVATE | Modifier.STATIC)) == 0;
            assertThat("Field: " + f.getName(), filter.filter(f), is(expected));
        }
    }
}
