package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addFieldFilter_Test {

    private ReadOptionsBuilder builder;

    @Mock
    private FieldFilter // Mockito will create a mock for us
    mockFilter;

    /**
     * Helper class with two fields. The filter will be configured to reject the {@code secret}
     * field.
     */
    static class SampleClass {

        public int secret;

        public int visible;
    }

    /**
     * Helper class used for field‑filtering tests.
     */
    static class TestClass {

        public int keep1;

        public int keep2;

        public int remove1;

        public int remove2;
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    @Test
    void addFieldFilter_isAppliedWhenReadingFields() throws Exception {
        // Configure the mock to filter out the field named "remove1"
        when(mockFilter.filter(any(Field.class))).thenAnswer(invocation -> {
            Field f = invocation.getArgument(0);
            return "remove1".equals(f.getName());
        });
        // Add the filter via the builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);
        assertSame(builder, returned, "addFieldFilter should return the same builder for chaining");
        // Build the options and ask for the deep declared fields of TestClass
        ReadOptions options = builder.build();
        Map<String, Field> fields = options.getDeepDeclaredFields(TestClass.class);
        // The "remove1" field should be filtered out, others should remain
        assertFalse(fields.containsKey("remove1"), "Filtered field 'remove1' should not appear");
        assertTrue(fields.containsKey("keep1"));
        assertTrue(fields.containsKey("keep2"));
        assertTrue(fields.containsKey("remove2"));
        assertEquals(3, fields.size(), "Exactly three fields should be present after filtering");
        // Verify that the filter was actually invoked for each field
        verify(mockFilter, atLeastOnce()).filter(any(Field.class));
    }

    @Test
    void addMultipleFieldFilters_areCombined() {
        // First filter removes "remove1"
        FieldFilter filter1 = mock(FieldFilter.class);
        when(filter1.filter(any(Field.class))).thenAnswer(invocation -> {
            Field f = invocation.getArgument(0);
            return "remove1".equals(f.getName());
        });
        // Second filter removes "remove2"
        FieldFilter filter2 = mock(FieldFilter.class);
        when(filter2.filter(any(Field.class))).thenAnswer(invocation -> {
            Field f = invocation.getArgument(0);
            return "remove2".equals(f.getName());
        });
        // Add both filters
        builder.addFieldFilter(filter1).addFieldFilter(filter2);
        ReadOptions options = builder.build();
        Map<String, Field> fields = options.getDeepDeclaredFields(TestClass.class);
        // Both fields should be filtered out, leaving only the keepers
        assertTrue(fields.containsKey("keep1"));
        assertTrue(fields.containsKey("keep2"));
        assertFalse(fields.containsKey("remove1"));
        assertFalse(fields.containsKey("remove2"));
        assertEquals(2, fields.size(), "Only the keep fields should remain after both filters");
        // Verify each filter was consulted
        verify(filter1, atLeastOnce()).filter(any(Field.class));
        verify(filter2, atLeastOnce()).filter(any(Field.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNullFilter_causesNullPointerExceptionWhenReadingFields() {
        // Add a null filter (builder does not validate)
        builder.addFieldFilter(null);
        ReadOptions options = builder.build();
        // The NPE is thrown inside fieldIsFiltered when it tries to invoke filter()
        assertThrows(NullPointerException.class, () -> options.getDeepDeclaredFields(TestClass.class), "Adding a null filter should lead to NPE when fields are inspected");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addStaticFieldFilter_returnsSameBuilderInstance() {
        StaticFieldFilter staticFilter = new StaticFieldFilter();
        ReadOptionsBuilder returned = builder.addFieldFilter(staticFilter);
        assertSame(builder, returned, "addFieldFilter should return the same builder for chaining even with a concrete filter");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addFieldFilter_allFieldsFilteredOut() {
        FieldFilter alwaysTrue = new FieldFilter() {

            @Override
            public boolean filter(Field f) {
                // filter everything
                return true;
            }
        };
        builder.addFieldFilter(alwaysTrue);
        ReadOptions options = builder.build();
        Map<String, Field> fields = options.getDeepDeclaredFields(TestClass.class);
        assertTrue(fields.isEmpty(), "When filter always returns true, the field map should be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addFieldFilter_noFieldsFilteredOut() {
        FieldFilter neverTrue = new FieldFilter() {

            @Override
            public boolean filter(Field f) {
                // never filter
                return false;
            }
        };
        builder.addFieldFilter(neverTrue);
        ReadOptions options = builder.build();
        Map<String, Field> fields = options.getDeepDeclaredFields(TestClass.class);
        assertEquals(4, fields.size(), "All declared fields should be present when filter never rejects");
        assertTrue(fields.containsKey("keep1"));
        assertTrue(fields.containsKey("keep2"));
        assertTrue(fields.containsKey("remove1"));
        assertTrue(fields.containsKey("remove2"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addDuplicateFilterInstance_behavesIdentically() {
        FieldFilter duplicate = new FieldFilter() {

            @Override
            public boolean filter(Field f) {
                return "remove1".equals(f.getName());
            }
        };
        // Add the same instance twice
        builder.addFieldFilter(duplicate).addFieldFilter(duplicate);
        ReadOptions options = builder.build();
        Map<String, Field> fields = options.getDeepDeclaredFields(TestClass.class);
        assertFalse(fields.containsKey("remove1"), "Field 'remove1' should be filtered out");
        assertTrue(fields.containsKey("keep1"));
        assertTrue(fields.containsKey("keep2"));
        assertTrue(fields.containsKey("remove2"));
        assertEquals(3, fields.size(), "Duplicate addition should not cause extra side‑effects");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addFieldFilter_filterThrowsRuntimeException() {
        FieldFilter exploding = new FieldFilter() {

            @Override
            public boolean filter(Field f) {
                throw new RuntimeException("filter failure");
            }
        };
        builder.addFieldFilter(exploding);
        ReadOptions options = builder.build();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> options.getDeepDeclaredFields(TestClass.class), "Exception from filter should propagate when fields are inspected");
        assertEquals("filter failure", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addFieldFilter_fluentChaining_returnsOriginalBuilder() {
        FieldFilter f1 = f -> false;
        FieldFilter f2 = f -> false;
        FieldFilter f3 = f -> false;
        ReadOptionsBuilder chained = builder.addFieldFilter(f1).addFieldFilter(f2).addFieldFilter(f3);
        assertSame(builder, chained, "Chained addFieldFilter calls must return the original builder instance");
    }
}
