package com.dominikdorn.javavienna.portal.usecase;

/**
 * Marker class for use cases that don't require any input.
 * This avoids having to use Void or null as input type.
 */
public final class VoidInput {
    public static final VoidInput INSTANCE = new VoidInput();
    
    private VoidInput() {
        // Private constructor to enforce singleton
    }
}