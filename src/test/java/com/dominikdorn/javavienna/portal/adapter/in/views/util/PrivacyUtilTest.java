package com.dominikdorn.javavienna.portal.adapter.in.views.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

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
    // Test email obfuscation - both username and domain are masked
    assertEquals("dom...@dom...", PrivacyUtil.obfuscateEmail("dominik@dominikdorn.com"));
    assertEquals("use...@exa...", PrivacyUtil.obfuscateEmail("user@example.org"));
    assertEquals("tes...@a.c...", PrivacyUtil.obfuscateEmail("test@a.co"));
    assertEquals("aij...@gma...", PrivacyUtil.obfuscateEmail("aijanam91@gmail.com"));
    assertEquals("", PrivacyUtil.obfuscateEmail(""));
    assertNull(PrivacyUtil.obfuscateEmail(null));

    // Test short usernames (3 chars or less - no masking needed)
    assertEquals("ab@exa...", PrivacyUtil.obfuscateEmail("ab@example.com"));
    assertEquals("abc@exa...", PrivacyUtil.obfuscateEmail("abc@example.com"));

    // Test short domains (3 chars or less - no masking needed)
    assertEquals("tes...@a.c", PrivacyUtil.obfuscateEmail("test@a.c"));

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
    assertEquals("dom...@dom...", PrivacyUtil.applyEmailPrivacy(email, true));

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
