package com.farmeris.mobile.core.rbac

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RbacPolicyTest {
    @Test
    fun adminAccess_allowsModeratorAdminSuperadmin_only() {
        assertFalse(RbacPolicy.canAccessAdmin(UserRole.GUEST))
        assertFalse(RbacPolicy.canAccessAdmin(UserRole.BUYER))
        assertFalse(RbacPolicy.canAccessAdmin(UserRole.SELLER))
        assertTrue(RbacPolicy.canAccessAdmin(UserRole.MODERATOR))
        assertTrue(RbacPolicy.canAccessAdmin(UserRole.ADMIN))
        assertTrue(RbacPolicy.canAccessAdmin(UserRole.SUPERADMIN))
    }

    @Test
    fun productCreation_allowsSellerAndAbove_only() {
        assertFalse(RbacPolicy.canCreateProduct(UserRole.GUEST))
        assertFalse(RbacPolicy.canCreateProduct(UserRole.BUYER))
        assertTrue(RbacPolicy.canCreateProduct(UserRole.SELLER))
        assertTrue(RbacPolicy.canCreateProduct(UserRole.MODERATOR))
        assertTrue(RbacPolicy.canCreateProduct(UserRole.ADMIN))
        assertTrue(RbacPolicy.canCreateProduct(UserRole.SUPERADMIN))
    }
}
