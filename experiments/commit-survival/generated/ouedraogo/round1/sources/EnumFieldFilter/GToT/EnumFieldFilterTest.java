package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Test suite for {@link EnumFieldFilter}.
 *
 * <p>
 * Steps performed in this test file:
 * <ol>
 *   <li>List public methods of {@code EnumFieldFilter}.</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Write dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single JUnit‑4 test class.</li>
 * </ol>
 *
 * The only public method in {@code EnumFieldFilter} is:
 * <pre>
 *     public boolean filter(Field field)
 * </pre>
 *
 * The tests below cover:
 * <ul>
 *   <li>Typical use‑cases (enum vs non‑enum fields).</li>
 *   <li>All field names that the filter is supposed to accept.</li>
 *   <li>Case‑insensitivity for the {@code ENUM$VALUES} name.</li>
 *   <li>Behaviour when {@code null} is supplied.</li>
 *   <li>Fields that should be rejected.</li>
 * </ul>
 */
public class EnumFieldFilterTest {

    /** The filter under test. */
    private final FieldFilter filter = new EnumFieldFilter();

    /* --------------------------------------------------------------------- */
    /* Helper test types                                                    */
    /* --------------------------------------------------------------------- */

    /** A regular (non‑enum) class used to obtain a non‑enum field. */
    private static class PlainClass {
        public int someInt;
    }

    /**
     * An enum that deliberately declares fields matching each of the names
     * that {@link EnumFieldFilter} is designed to accept.
     *
     * <p>All fields are {@code public} so that they are visible via reflection
     * without having to break encapsulation.</p>
     */
    private enum TestEnum {
        ONE, TWO;

        // field names that the filter should accept
        public String internal;   // exact match "internal"
        public static TestEnum[] enum$values = values(); // lower‑case variant
        public String hash;       // exact match "hash"
        public int ordinal;       // exact match "ordinal"
        // a field that should NOT be accepted
        public String notRelevant;
    }

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    /** Verify that a field from a non‑enum class is always rejected. */
    @Test
    public void filter_returnsFalse_forNonEnumField() throws Exception {
        Field field = PlainClass.class.getDeclaredField("someInt");
        assertFalse("Non‑enum fields must be filtered out (return false).",
                filter.filter(field));
    }

    /** Verify that an enum field whose name does not match any filter rule is rejected. */
    @Test
    public void filter_returnsFalse_forEnumIrrelevantField() throws Exception {
        Field field = TestEnum.class.getDeclaredField("notRelevant");
        assertFalse("Enum fields not matching filter names must return false.",
                filter.filter(field));
    }

    /** Verify that the field named exactly "internal" in an enum is accepted. */
    @Test
    public void filter_returnsTrue_forInternalField() throws Exception {
        Field field = TestEnum.class.getDeclaredField("internal");
        assertTrue("Enum field named \"internal\" must be accepted.",
                filter.filter(field));
    }

    /** Verify that the field named exactly "hash" in an enum is accepted. */
    @Test
    public void filter_returnsTrue_forHashField() throws Exception {
        Field field = TestEnum.class.getDeclaredField("hash");
        assertTrue("Enum field named \"hash\" must be accepted.",
                filter.filter(field));
    }

    /** Verify that the field named exactly "ordinal" in an enum is accepted. */
    @Test
    public void filter_returnsTrue_forOrdinalField() throws Exception {
        Field field = TestEnum.class.getDeclaredField("ordinal");
        assertTrue("Enum field named \"ordinal\" must be accepted.",
                filter.filter(field));
    }

    /** Verify that the field named "enum$values" (any case) in an enum is accepted. */
    @Test
    public void filter_returnsTrue_forEnumValuesField_IgnoringCase() throws Exception {
        Field field = TestEnum.class.getDeclaredField("enum$values");
        assertTrue("Enum field named \"ENUM$VALUES\" (case‑insensitive) must be accepted.",
                filter.filter(field));
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    /**
     * The contract of {@link EnumFieldFilter#filter(Field)} does not define
     * handling of {@code null}. The implementation will throw a
     * {@link NullPointerException} when {@code field} is {@code null}
     * because it immediately dereferences the argument.
     */
    @Test(expected = NullPointerException.class)
    public void filter_throwsNPE_whenFieldIsNull() {
        filter.filter(null);
    }

    /**
     * Verify that synthetic fields generated by the compiler for an enum
     * (e.g., "$VALUES") are *not* accepted unless their name matches one of
     * the explicit checks.  The synthetic "$VALUES" field is different from
     * "ENUM$VALUES", so it must be rejected.
     */
    @Test
    public void filter_returnsFalse_forSyntheticEnumValuesField() throws Exception {
        // The compiler creates a synthetic field named "$VALUES" for enums.
        Field syntheticValues = null;
        for (Field f : TestEnum.class.getDeclaredFields()) {
            if (f.getName().equals("$VALUES")) {
                syntheticValues = f;
                break;
            }
        }
        // If the synthetic field is present, ensure the filter rejects it.
        if (syntheticValues != null) {
            assertFalse("Synthetic \"$VALUES\" field must be rejected.",
                    filter.filter(syntheticValues));
        }
    }

    /**
     * Verify that the filter works correctly when the enum field is declared
     * in a superclass of the enum.  In Java enums cannot extend other classes,
     * but they do inherit from {@code java.lang.Enum}.  This test ensures that
     * the filter only looks at the declaring class (the enum itself) and not
     * at the superclass.
     */
    @Test
    public void filter_usesDeclaringClass_notSuperclass() throws Exception {
        // The field "name" is declared in java.lang.Enum, not in TestEnum.
        Field nameField = java.lang.Enum.class.getDeclaredField("name");
        // Declaring class is Enum, which is not an enum type, so filter must return false.
        assertFalse("Fields declared in java.lang.Enum must be rejected.",
                filter.filter(nameField));
    }
}
