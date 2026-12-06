package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Unit tests for {@link StaticFieldFilter}.
 *
 * These tests verify that the filter correctly identifies static fields
 * across a variety of visibility and inheritance scenarios, and that it
 * behaves as expected when given invalid input.
 */
public class StaticFieldFilterTest {

    /** Simple class containing a mixture of static and instance fields. */
    private static class SampleClass {
        public static int staticPublic = 1;
        private static final String staticPrivateFinal = "CONST";
        protected static long staticProtected = 2L;

        public int instancePublic = 10;
        private int instancePrivate = 20;
        protected long instanceProtected = 30L;
        int packagePrivate = 40;
    }

    /** Subclass that inherits static fields and declares its own. */
    private static class SubSample extends SampleClass {
        public static double staticSub = 3.14;
        private static boolean staticSubPrivate = true;
        public String instanceSub = "instance";
    }

    private final FieldFilter filter = new StaticFieldFilter();

    /** Helper to retrieve a declared field and make it accessible. */
    private Field getDeclaredField(Class<?> clazz, String name) throws NoSuchFieldException {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /** Helper to retrieve a public field (including inherited). */
    private Field getPublicField(Class<?> clazz, String name) throws NoSuchFieldException {
        Field f = clazz.getField(name);
        f.setAccessible(true);
        return f;
    }

    @Test
    public void testStaticPublicFieldIsFiltered() throws Exception {
        Field field = getDeclaredField(SampleClass.class, "staticPublic");
        assertTrue("staticPublic should be identified as static", filter.filter(field));
        assertTrue("Modifier.isStatic should agree", Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testStaticPrivateFinalFieldIsFiltered() throws Exception {
        Field field = getDeclaredField(SampleClass.class, "staticPrivateFinal");
        assertTrue("staticPrivateFinal should be identified as static", filter.filter(field));
        assertTrue(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testStaticProtectedFieldIsFiltered() throws Exception {
        Field field = getDeclaredField(SampleClass.class, "staticProtected");
        assertTrue(filter.filter(field));
        assertTrue(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testInstancePublicFieldIsNotFiltered() throws Exception {
        Field field = getDeclaredField(SampleClass.class, "instancePublic");
        assertFalse("instancePublic should NOT be identified as static", filter.filter(field));
        assertFalse(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testInstancePrivateFieldIsNotFiltered() throws Exception {
        Field field = getDeclaredField(SampleClass.class, "instancePrivate");
        assertFalse(filter.filter(field));
        assertFalse(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testInstanceProtectedFieldIsNotFiltered() throws Exception {
        Field field = getDeclaredField(SampleClass.class, "instanceProtected");
        assertFalse(filter.filter(field));
        assertFalse(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testPackagePrivateInstanceFieldIsNotFiltered() throws Exception {
        Field field = getDeclaredField(SampleClass.class, "packagePrivate");
        assertFalse(filter.filter(field));
        assertFalse(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testStaticFieldInheritedFromSuperclassIsFiltered() throws Exception {
        // staticPublic is public static in SampleClass, inherited by SubSample
        Field field = getPublicField(SubSample.class, "staticPublic");
        assertTrue("Inherited staticPublic should be identified as static", filter.filter(field));
        assertTrue(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testStaticFieldDeclaredInSubclassIsFiltered() throws Exception {
        Field field = getDeclaredField(SubSample.class, "staticSub");
        assertTrue(filter.filter(field));
        assertTrue(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testStaticPrivateFieldDeclaredInSubclassIsFiltered() throws Exception {
        Field field = getDeclaredField(SubSample.class, "staticSubPrivate");
        assertTrue(filter.filter(field));
        assertTrue(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testInstanceFieldDeclaredInSubclassIsNotFiltered() throws Exception {
        Field field = getDeclaredField(SubSample.class, "instanceSub");
        assertFalse(filter.filter(field));
        assertFalse(Modifier.isStatic(field.getModifiers()));
    }

    @Test
    public void testNullFieldThrowsNullPointerException() {
        try {
            filter.filter(null);
            fail("Calling filter(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected behavior
        }
    }

    @Test
    public void testFilterConsistencyWithModifierUtility() throws Exception {
        // Verify that for every field in SampleClass the filter result matches Modifier.isStatic
        for (Field f : SampleClass.class.getDeclaredFields()) {
            f.setAccessible(true);
            boolean expected = Modifier.isStatic(f.getModifiers());
            assertThat("Filter result should match Modifier.isStatic for field: " + f.getName(),
                    filter.filter(f), Matchers.is(expected));
        }

        // And also for SubSample fields
        for (Field f : SubSample.class.getDeclaredFields()) {
            f.setAccessible(true);
            boolean expected = Modifier.isStatic(f.getModifiers());
            assertThat("Filter result should match Modifier.isStatic for field: " + f.getName(),
                    filter.filter(f), Matchers.is(expected));
        }
    }
}
