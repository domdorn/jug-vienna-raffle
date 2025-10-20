package com.dominikdorn.javavienna.portal.security.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.annotation.security.RolesAllowed;

/** Annotation to mark that a view or method requires the ADMIN role. */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@RolesAllowed("ADMIN")
public @interface RequiresAdmin {}
