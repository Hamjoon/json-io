package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.List;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentFieldFilter_Test {

    /**
     * Simple bean with a public field and no accessor method.
     */
    public static class SimpleBean {

        public int secret = 42;
    }

    /**
     * FieldFilter that matches a field by name.
     */
    static class SimpleFieldFilter implements FieldFilter {

        private final String fieldName;

        SimpleFieldFilter(String fieldName) {
            this.fieldName = fieldName;
        }

        @Override
        public boolean filter(Field f) {
            return f.getName().equals(fieldName);
        }
    }

    @BeforeEach
    void clearStaticMap() {
        // Ensure a clean state for every test method.
        getBaseFieldFilters().clear();
    }

    /**
     * Access to the package‑private static map that holds the permanent field filters.
     */
    private static Map<String, FieldFilter> getBaseFieldFilters() {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
            f.setAccessible(true);
            return (Map<String, FieldFilter>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access BASE_FIELD_FILTERS", e);
        }
    }

    @Test
    void testAddPermanentFieldFilter() {
        // Verify that without any permanent filter the field is present.
        WriteOptions before = new WriteOptionsBuilder().build();
        List<Accessor> preAccessors = before.getAccessorsForClass(SimpleBean.class);
        boolean preHasSecret = preAccessors.stream().anyMatch(a -> "secret".equals(a.getActualFieldName()));
        assertTrue(preHasSecret, "Field 'secret' should be accessible before adding filter");
        // Add a permanent field filter that excludes the field named \"secret\".
        WriteOptionsBuilder.addPermanentFieldFilter("excludeSecret", new SimpleFieldFilter("secret"));
        // Build a new WriteOptions instance and verify the field is no longer accessible.
        WriteOptions after = new WriteOptionsBuilder().build();
        List<Accessor> postAccessors = after.getAccessorsForClass(SimpleBean.class);
        boolean postHasSecret = postAccessors.stream().anyMatch(a -> "secret".equals(a.getActualFieldName()));
        assertFalse(postHasSecret, "Field 'secret' should be filtered out after adding permanent filter");
    }

    /* -------------------------------------------------------------
     *  Basic functionality – adding distinct filters
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addPermanentFieldFilter - basic functionality")
    void testBasicFunctionality() {
        // first filter
        FieldFilter staticFilter = new StaticFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("testFilter1", staticFilter);
        // second filter
        FieldFilter enumFilter = new EnumFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("testFilter2", enumFilter);
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertSame(staticFilter, map.get("testFilter1"), "Key \"testFilter1\" must map to the provided StaticFieldFilter instance");
        assertSame(enumFilter, map.get("testFilter2"), "Key \"testFilter2\" must map to the provided EnumFieldFilter instance");
    }

    /* -------------------------------------------------------------
     *  Null name argument – should throw NPE and leave map unchanged
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addPermanentFieldFilter - null name argument")
    void testNullNameArgument() {
        FieldFilter filter = new StaticFieldFilter();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentFieldFilter(null, filter), "Passing a null name should throw NullPointerException");
        // map must stay empty
        assertTrue(getBaseFieldFilters().isEmpty(), "BASE_FIELD_FILTERS must remain unchanged after NPE");
    }

    /* -------------------------------------------------------------
     *  Null filter argument – should throw NPE and leave map unchanged
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addPermanentFieldFilter - null filter argument")
    void testNullFilterArgument() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentFieldFilter("nullFilter", null), "Passing a null FieldFilter should throw NullPointerException");
        // map must stay empty
        assertTrue(getBaseFieldFilters().isEmpty(), "BASE_FIELD_FILTERS must remain unchanged after NPE");
    }

    /* -------------------------------------------------------------
     *  Empty string name – valid key for ConcurrentHashMap
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addPermanentFieldFilter - empty string name")
    void testEmptyStringName() {
        FieldFilter staticFilter = new StaticFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("", staticFilter);
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertSame(staticFilter, map.get(""), "Empty string key must map to the provided StaticFieldFilter instance");
    }

    /* -------------------------------------------------------------
     *  Overwrite existing filter – map size stays 1, value is replaced
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addPermanentFieldFilter - overwrite existing filter")
    void testOverwriteExistingFilter() {
        // first insertion
        FieldFilter first = new StaticFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("dupFilter", first);
        // second insertion with same key but different implementation
        FieldFilter second = new EnumFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("dupFilter", second);
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(1, map.size(), "Map size must remain 1 after overwriting");
        assertSame(second, map.get("dupFilter"), "Key \"dupFilter\" must map to the second (overwritten) EnumFieldFilter instance");
    }

    /* -------------------------------------------------------------
     *  Multiple distinct entries – both should coexist
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addPermanentFieldFilter - multiple distinct entries")
    void testMultipleDistinctEntries() {
        FieldFilter filterA = new StaticFieldFilter();
        FieldFilter filterB = new EnumFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("filterA", filterA);
        WriteOptionsBuilder.addPermanentFieldFilter("filterB", filterB);
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(2, map.size(), "Map should contain two distinct entries");
        assertSame(filterA, map.get("filterA"), "Key \"filterA\" must map to the provided StaticFieldFilter instance");
        assertSame(filterB, map.get("filterB"), "Key \"filterB\" must map to the provided EnumFieldFilter instance");
    }
}
