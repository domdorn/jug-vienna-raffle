-- Add new speaker badges
INSERT INTO speaker_badge (name, description, icon_url) VALUES
    ('Oracle ACE', 'Oracle ACE Program member', NULL),
    ('Google Cloud Champion', 'Google Cloud Champion', NULL),
    ('Microsoft MVP', 'Microsoft Most Valuable Professional', NULL),
    ('Spring Champion', 'Spring Framework Champion', NULL),
    ('Apache Committer', 'Apache Software Foundation Committer', NULL),
    ('Apache PMC Member', 'Apache Project Management Committee Member', NULL),
    ('Micronaut Champion', 'Micronaut Framework Champion', NULL),
    ('Micronaut Contributor', 'Micronaut Framework Contributor', NULL),
    ('Quarkus Ambassador', 'Quarkus Framework Ambassador', NULL),
    ('Quarkus Contributor', 'Quarkus Framework Contributor', NULL),
    ('Eclipse Foundation Committer', 'Eclipse Foundation Committer', NULL),
    ('Eclipse Foundation Community Leader', 'Eclipse Foundation Community Leader', NULL),
    ('OpenJDK Committer', 'OpenJDK Project Committer', NULL),
    ('OpenJDK Reviewer', 'OpenJDK Project Reviewer', NULL)
ON CONFLICT (name) DO NOTHING;