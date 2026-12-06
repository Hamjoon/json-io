package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link StaticFieldFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic functionality – static fields are accepted, non‑static fields are rejected.</li>
 *   <li>Various modifier combinations (static + final, static + volatile, etc.).</li>
 *   <li>Edge‑case handling – passing {@code null} should result in {@link NullPointerException}.</li>
 * </ul>
 */
public class StaticFieldFilterTest {

    /** Helper class containing a mix of static and instance fields used for reflection. */
    private static class SampleClass {
        public static int staticInt;
        public static final String STATIC_FINAL_STRING = "constant";
        public static volatile long staticVolatileLong;
        public int instanceInt;
        protected static double staticProtectedDouble;
        private static boolean staticPrivateBoolean;
    }

    /** The object under test. */
    private final FieldFilter filter = new StaticFieldFilter();

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void filter_ShouldReturnTrue_ForStaticField() throws Exception {
        Field staticField = SampleClass.class.getField("staticInt");
        assertTrue("Static field should be accepted", filter.filter(staticField));
    }

    @Test
    public void filter_ShouldReturnFalse_ForInstanceField() throws Exception {
        Field instanceField = SampleClass.class.getDeclaredField("instanceInt");
        assertFalse("Instance field should be rejected", filter.filter(instanceField));
    }

    // ----------------------------------------------------------------------
    // Modifier‑combination tests
    // ----------------------------------------------------------------------

    @Test
    public void filter_ShouldReturnTrue_ForStaticFinalField() throws Exception {
        Field staticFinal = SampleClass.class.getField("STATIC_FINAL_STRING");
        assertTrue("Static final field should be accepted", filter.filter(staticFinal));
    }

    @Test
    public void filter_ShouldReturnTrue_ForStaticVolatileField() throws Exception {
        Field staticVolatile = SampleClass.class.getDeclaredField("staticVolatileLong");
        assertTrue("Static volatile field should be accepted", filter.filter(staticVolatile));
    }

    @Test
    public void filter_ShouldReturnTrue_ForProtectedStaticField() throws Exception {
        Field protectedStatic = SampleClass.class.getDeclaredField("staticProtectedDouble");
        assertTrue("Protected static field should be accepted", filter.filter(protectedStatic));
    }

    @Test
    public void filter_ShouldReturnTrue_ForPrivateStaticField() throws Exception {
        Field privateStatic = SampleClass.class.getDeclaredField("staticPrivateBoolean");
        assertTrue("Private static field should be accepted", filter.filter(privateStatic));
    }

    // ----------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void filter_ShouldThrowNullPointerException_WhenFieldIsNull() {
        filter.filter(null);
    }

    // ----------------------------------------------------------------------
    // Additional sanity check using Hamcrest matchers (demonstrates alternative assertion style)
    // ----------------------------------------------------------------------

    @Test
    public void filter_HamcrestMatcher_ShouldIdentifyStaticField() throws Exception {
        Field staticField = SampleClass.class.getDeclaredField("staticProtectedDouble");
        assertThat("Hamcrest matcher – static field", filter.filter(staticField), is(true));
    }

    @Test
    public void filter_HamcrestMatcher_ShouldIdentifyInstanceField() throws Exception {
        Field instanceField = SampleClass.class.getDeclaredField("instanceInt");
        assertThat("Hamcrest matcher – instance field", filter.filter(instanceField), is(false));
    }
}
