package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

class CompanyWriteJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {

  @Autowired private CompanyWriteJdbiAdapter companyAdapter;

  @Autowired private SpeakerWriteJdbiAdapter speakerAdapter;

  private Long speakerId;

  @BeforeEach
  void setUp() {
    clearDatabase();

    // Create a test speaker
    SpeakerRecord speaker =
        new SpeakerRecord(
            null,
            "Test Speaker",
            "Test bio",
            null, // profilePicUrl
            null, // profileImageUuid
            "https://linkedin.com/in/test",
            "test_speaker",
            "test",
            null, // websiteUrl
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    SpeakerRecord savedSpeaker = speakerAdapter.save(speaker);
    speakerId = savedSpeaker.id();
  }

  @Test
  void save_shouldCreateNewCompany() {
    // Given
    UUID logoImageUuid = UUID.randomUUID();
    CompanyRecord company =
        new CompanyRecord(
            null,
            "Tech Corp",
            "https://techcorp.com/logo.png",
            logoImageUuid,
            "https://techcorp.com",
            "Leading technology company",
            LocalDateTime.now(),
            LocalDateTime.now());

    // When
    CompanyRecord savedCompany = companyAdapter.save(company);

    // Then
    assertThat(savedCompany.id()).isNotNull();
    assertThat(savedCompany.name()).isEqualTo("Tech Corp");
    assertThat(savedCompany.logoUrl()).isEqualTo("https://techcorp.com/logo.png");
    assertThat(savedCompany.logoImageUuid()).isEqualTo(logoImageUuid);
    assertThat(savedCompany.websiteUrl()).isEqualTo("https://techcorp.com");
    assertThat(savedCompany.description()).isEqualTo("Leading technology company");
    assertThat(savedCompany.createdAt()).isNotNull();
    assertThat(savedCompany.updatedAt()).isNotNull();
  }

  @Test
  void update_shouldUpdateExistingCompany() {
    // Given
    CompanyRecord company =
        new CompanyRecord(
            null,
            "Original Corp",
            "https://original.com/logo.png",
            null,
            "https://original.com",
            "Original description",
            LocalDateTime.now(),
            LocalDateTime.now());
    CompanyRecord savedCompany = companyAdapter.save(company);

    // When
    UUID newLogoUuid = UUID.randomUUID();
    CompanyRecord updatedCompany =
        new CompanyRecord(
            savedCompany.id(),
            "Updated Corp",
            "https://updated.com/logo.png",
            newLogoUuid,
            "https://updated.com",
            "Updated description",
            savedCompany.createdAt(),
            LocalDateTime.now());
    CompanyRecord result = companyAdapter.update(updatedCompany);

    // Then
    assertThat(result.name()).isEqualTo("Updated Corp");
    assertThat(result.logoUrl()).isEqualTo("https://updated.com/logo.png");
    assertThat(result.logoImageUuid()).isEqualTo(newLogoUuid);
    assertThat(result.websiteUrl()).isEqualTo("https://updated.com");
    assertThat(result.description()).isEqualTo("Updated description");
  }

  @Test
  void update_shouldThrowExceptionForNonExistentCompany() {
    // Given
    CompanyRecord nonExistentCompany =
        new CompanyRecord(
            9999L,
            "Non-existent",
            null,
            null,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now());

    // When/Then
    assertThatThrownBy(() -> companyAdapter.update(nonExistentCompany))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Company not found with id: 9999");
  }

  @Test
  void deleteById_shouldDeleteCompany() {
    // Given
    CompanyRecord company =
        new CompanyRecord(
            null,
            "To Delete Corp",
            null,
            null,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now());
    CompanyRecord savedCompany = companyAdapter.save(company);

    // When
    boolean deleted = companyAdapter.deleteById(savedCompany.id());

    // Then
    assertThat(deleted).isTrue();
    Optional<CompanyRecord> foundCompany = companyAdapter.findById(savedCompany.id());
    assertThat(foundCompany).isEmpty();
  }

  @Test
  void findByName_shouldReturnCompanyIgnoringCase() {
    // Given
    CompanyRecord company =
        new CompanyRecord(
            null,
            "UniQue NaMe Corp",
            null,
            null,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now());
    companyAdapter.save(company);

    // When
    Optional<CompanyRecord> found1 = companyAdapter.findByName("UniQue NaMe Corp");
    Optional<CompanyRecord> found2 = companyAdapter.findByName("unique name corp");
    Optional<CompanyRecord> found3 = companyAdapter.findByName("UNIQUE NAME CORP");

    // Then
    assertThat(found1).isPresent();
    assertThat(found2).isPresent();
    assertThat(found3).isPresent();
    assertThat(found1.get().name()).isEqualTo("UniQue NaMe Corp");
  }

  @Test
  void findById_shouldReturnCompany() {
    // Given
    CompanyRecord company =
        new CompanyRecord(
            null,
            "Find By Id Corp",
            null,
            null,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now());
    CompanyRecord savedCompany = companyAdapter.save(company);

    // When
    Optional<CompanyRecord> found = companyAdapter.findById(savedCompany.id());

    // Then
    assertThat(found).isPresent();
    assertThat(found.get().name()).isEqualTo("Find By Id Corp");
  }

  @Test
  void findAll_shouldReturnAllCompaniesOrderedByName() {
    // Given
    companyAdapter.save(
        new CompanyRecord(
            null, "Zebra Corp", null, null, null, null, LocalDateTime.now(), LocalDateTime.now()));
    companyAdapter.save(
        new CompanyRecord(
            null, "Alpha Corp", null, null, null, null, LocalDateTime.now(), LocalDateTime.now()));
    companyAdapter.save(
        new CompanyRecord(
            null, "Beta Corp", null, null, null, null, LocalDateTime.now(), LocalDateTime.now()));

    // When
    List<CompanyRecord> companies = companyAdapter.findAll();

    // Then
    assertThat(companies).hasSize(3);
    assertThat(companies)
        .extracting(CompanyRecord::name)
        .containsExactly("Alpha Corp", "Beta Corp", "Zebra Corp");
  }

  @Test
  void findByNameContaining_shouldReturnMatchingCompanies() {
    // Given
    companyAdapter.save(
        new CompanyRecord(
            null,
            "Tech Solutions Inc",
            null,
            null,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now()));
    companyAdapter.save(
        new CompanyRecord(
            null,
            "Advanced Tech Corp",
            null,
            null,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now()));
    companyAdapter.save(
        new CompanyRecord(
            null, "Finance Ltd", null, null, null, null, LocalDateTime.now(), LocalDateTime.now()));

    // When
    List<CompanyRecord> techCompanies = companyAdapter.findByNameContaining("tech");

    // Then
    assertThat(techCompanies).hasSize(2);
    assertThat(techCompanies)
        .extracting(CompanyRecord::name)
        .containsExactlyInAnyOrder("Tech Solutions Inc", "Advanced Tech Corp");
  }

  @Test
  void existsByName_shouldReturnTrueForExistingCompany() {
    // Given
    companyAdapter.save(
        new CompanyRecord(
            null,
            "Existing Corp",
            null,
            null,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // When
    boolean exists1 = companyAdapter.existsByName("Existing Corp");
    boolean exists2 = companyAdapter.existsByName("existing corp"); // case insensitive
    boolean exists3 = companyAdapter.existsByName("Non-existent Corp");

    // Then
    assertThat(exists1).isTrue();
    assertThat(exists2).isTrue();
    assertThat(exists3).isFalse();
  }

  @Test
  void existsByNameAndNotId_shouldCheckUniqueNameExcludingId() {
    // Given
    CompanyRecord company1 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Company A",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));
    CompanyRecord company2 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Company B",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // When
    boolean exists1 =
        companyAdapter.existsByNameAndNotId("Company A", company1.id()); // same company
    boolean exists2 =
        companyAdapter.existsByNameAndNotId("Company A", company2.id()); // different company
    boolean exists3 =
        companyAdapter.existsByNameAndNotId("Company C", company1.id()); // non-existent name

    // Then
    assertThat(exists1).isFalse(); // same company, so not a duplicate
    assertThat(exists2).isTrue(); // different company with same name
    assertThat(exists3).isFalse(); // name doesn't exist
  }

  @Test
  void saveSpeakerCompany_shouldCreateNewRelationship() {
    // Given
    CompanyRecord company =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Test Company",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerCompanyRecord speakerCompany =
        new SpeakerCompanyRecord(
            null,
            speakerId,
            company.id(),
            LocalDate.now().minusYears(2),
            null,
            "Senior Developer",
            true,
            LocalDateTime.now(),
            LocalDateTime.now());

    // When
    SpeakerCompanyRecord saved = companyAdapter.saveSpeakerCompany(speakerCompany);

    // Then
    assertThat(saved.id()).isNotNull();
    assertThat(saved.speakerId()).isEqualTo(speakerId);
    assertThat(saved.companyId()).isEqualTo(company.id());
    assertThat(saved.jobTitle()).isEqualTo("Senior Developer");
    assertThat(saved.current()).isTrue();
    assertThat(saved.startDate()).isEqualTo(LocalDate.now().minusYears(2));
    assertThat(saved.endDate()).isNull();
  }

  @Test
  void saveSpeakerCompany_shouldUpdateExistingRelationship() {
    // Given
    CompanyRecord company =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Test Company",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerCompanyRecord original =
        companyAdapter.saveSpeakerCompany(
            new SpeakerCompanyRecord(
                null,
                speakerId,
                company.id(),
                LocalDate.now().minusYears(2),
                null,
                "Junior Developer",
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // When
    SpeakerCompanyRecord updated =
        new SpeakerCompanyRecord(
            original.id(),
            speakerId,
            company.id(),
            LocalDate.now().minusYears(3),
            LocalDate.now().minusMonths(1),
            "Senior Developer",
            false,
            original.createdAt(),
            LocalDateTime.now());
    SpeakerCompanyRecord result = companyAdapter.saveSpeakerCompany(updated);

    // Then
    assertThat(result.id()).isEqualTo(original.id());
    assertThat(result.jobTitle()).isEqualTo("Senior Developer");
    assertThat(result.current()).isFalse();
    assertThat(result.startDate()).isEqualTo(LocalDate.now().minusYears(3));
    assertThat(result.endDate()).isEqualTo(LocalDate.now().minusMonths(1));
  }

  @Test
  void findSpeakerCompaniesBySpeakerId_shouldReturnAllCompaniesForSpeaker() {
    // Given
    CompanyRecord company1 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Company 1",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));
    CompanyRecord company2 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Company 2",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speakerId,
            company1.id(),
            LocalDate.now().minusYears(3),
            LocalDate.now().minusYears(1),
            "Developer",
            false,
            LocalDateTime.now(),
            LocalDateTime.now()));

    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speakerId,
            company2.id(),
            LocalDate.now().minusYears(1),
            null,
            "Tech Lead",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // When
    List<SpeakerCompanyRecord> companies =
        companyAdapter.findSpeakerCompaniesBySpeakerId(speakerId);

    // Then
    assertThat(companies).hasSize(2);
    assertThat(companies.get(0).companyId()).isEqualTo(company2.id()); // More recent first
    assertThat(companies.get(0).current()).isTrue();
    assertThat(companies.get(1).companyId()).isEqualTo(company1.id());
    assertThat(companies.get(1).current()).isFalse();
  }

  @Test
  void findCurrentCompanyBySpeakerId_shouldReturnCurrentCompany() {
    // Given
    CompanyRecord oldCompany =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Old Company",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));
    CompanyRecord currentCompany =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Current Company",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speakerId,
            oldCompany.id(),
            LocalDate.now().minusYears(3),
            LocalDate.now().minusYears(1),
            "Developer",
            false,
            LocalDateTime.now(),
            LocalDateTime.now()));

    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speakerId,
            currentCompany.id(),
            LocalDate.now().minusYears(1),
            null,
            "Tech Lead",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // When
    Optional<SpeakerCompanyRecord> current =
        companyAdapter.findCurrentCompanyBySpeakerId(speakerId);

    // Then
    assertThat(current).isPresent();
    assertThat(current.get().companyId()).isEqualTo(currentCompany.id());
    assertThat(current.get().current()).isTrue();
    assertThat(current.get().jobTitle()).isEqualTo("Tech Lead");
  }

  @Test
  void updateSpeakerCompanies_shouldReplaceAllCompanies() {
    // Given
    CompanyRecord company1 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Company 1",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));
    CompanyRecord company2 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Company 2",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));
    CompanyRecord company3 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Company 3",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // Add initial companies
    companyAdapter.updateSpeakerCompanies(speakerId, Arrays.asList(company1.id(), company2.id()));

    // When - replace with different companies
    companyAdapter.updateSpeakerCompanies(speakerId, Arrays.asList(company2.id(), company3.id()));

    // Then
    List<SpeakerCompanyRecord> companies =
        companyAdapter.findSpeakerCompaniesBySpeakerId(speakerId);
    assertThat(companies).hasSize(2);
    assertThat(companies)
        .extracting(SpeakerCompanyRecord::companyId)
        .containsExactlyInAnyOrder(company2.id(), company3.id());
  }

  @Test
  void deleteSpeakerCompany_shouldRemoveRelationship() {
    // Given
    CompanyRecord company =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Test Company",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerCompanyRecord speakerCompany =
        companyAdapter.saveSpeakerCompany(
            new SpeakerCompanyRecord(
                null,
                speakerId,
                company.id(),
                LocalDate.now(),
                null,
                "Developer",
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // When
    companyAdapter.deleteSpeakerCompany(speakerCompany.id());

    // Then
    List<SpeakerCompanyRecord> companies =
        companyAdapter.findSpeakerCompaniesBySpeakerId(speakerId);
    assertThat(companies).isEmpty();
  }

  @Test
  void findCompanyBySpeakerIdAndDate_shouldReturnCompanyAtSpecificDate() {
    // Given
    CompanyRecord company1 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Old Company",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));
    CompanyRecord company2 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Current Company",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speakerId,
            company1.id(),
            LocalDate.of(2020, 1, 1),
            LocalDate.of(2022, 12, 31),
            "Developer",
            false,
            LocalDateTime.now(),
            LocalDateTime.now()));

    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speakerId,
            company2.id(),
            LocalDate.of(2023, 1, 1),
            null,
            "Tech Lead",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // When
    Optional<SpeakerCompanyRecord> at2021 =
        companyAdapter.findCompanyBySpeakerIdAndDate(speakerId, LocalDate.of(2021, 6, 15));
    Optional<SpeakerCompanyRecord> at2023 =
        companyAdapter.findCompanyBySpeakerIdAndDate(speakerId, LocalDate.of(2023, 6, 15));
    Optional<SpeakerCompanyRecord> at2019 =
        companyAdapter.findCompanyBySpeakerIdAndDate(speakerId, LocalDate.of(2019, 6, 15));

    // Then
    assertThat(at2021).isPresent();
    assertThat(at2021.get().companyId()).isEqualTo(company1.id());

    assertThat(at2023).isPresent();
    assertThat(at2023.get().companyId()).isEqualTo(company2.id());

    assertThat(at2019).isEmpty(); // Before any employment
  }
}
