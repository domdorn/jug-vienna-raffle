package com.dominikdorn.javavienna.portal.adapter.in.views.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrivacyUtilTest {

    @Test
    void testObfuscateName() {
        // Test full name obfuscation
        assertEquals("Dominik D.", PrivacyUtil.obfuscateName("Dominik Dorn"));
        assertEquals("John J.", PrivacyUtil.obfuscateName("John Smith Johnson"));
        assertEquals("Maria", PrivacyUtil.obfuscateName("Maria"));
        assertEquals("", PrivacyUtil.obfuscateName(""));
        assertNull(PrivacyUtil.obfuscateName(null));
        assertEquals("Test", PrivacyUtil.obfuscateName("  Test  ")); // Test trimming
    }

    @Test
    void testObfuscateEmail() {
        // Test email obfuscation
        assertEquals("dominik@dom...", PrivacyUtil.obfuscateEmail("dominik@dominikdorn.com"));
        assertEquals("user@exa...", PrivacyUtil.obfuscateEmail("user@example.org"));
        assertEquals("test@a.c...", PrivacyUtil.obfuscateEmail("test@a.co"));
        assertEquals("", PrivacyUtil.obfuscateEmail(""));
        assertNull(PrivacyUtil.obfuscateEmail(null));
        
        // Test invalid emails (should return as-is)
        assertEquals("invalid", PrivacyUtil.obfuscateEmail("invalid"));
        assertEquals("@invalid", PrivacyUtil.obfuscateEmail("@invalid"));
        assertEquals("invalid@", PrivacyUtil.obfuscateEmail("invalid@"));
    }

    @Test
    void testObfuscateMeetupId() {
        // Test meetup ID obfuscation
        assertEquals("123...", PrivacyUtil.obfuscateMeetupId("123456789"));
        assertEquals("abc", PrivacyUtil.obfuscateMeetupId("abc"));
        assertEquals("", PrivacyUtil.obfuscateMeetupId(""));
        assertNull(PrivacyUtil.obfuscateMeetupId(null));
    }

    @Test
    void testApplyNamePrivacy() {
        String name = "Dominik Dorn";
        
        // Privacy mode enabled
        assertEquals("Dominik D.", PrivacyUtil.applyNamePrivacy(name, true));
        
        // Privacy mode disabled
        assertEquals("Dominik Dorn", PrivacyUtil.applyNamePrivacy(name, false));
    }

    @Test
    void testApplyEmailPrivacy() {
        String email = "dominik@dominikdorn.com";
        
        // Privacy mode enabled
        assertEquals("dominik@dom...", PrivacyUtil.applyEmailPrivacy(email, true));
        
        // Privacy mode disabled
        assertEquals("dominik@dominikdorn.com", PrivacyUtil.applyEmailPrivacy(email, false));
    }

    @Test
    void testApplyMeetupIdPrivacy() {
        String meetupId = "123456789";
        
        // Privacy mode enabled
        assertEquals("123...", PrivacyUtil.applyMeetupIdPrivacy(meetupId, true));
        
        // Privacy mode disabled
        assertEquals("123456789", PrivacyUtil.applyMeetupIdPrivacy(meetupId, false));
    }
}