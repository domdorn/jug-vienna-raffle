-- Import speakers and talks from Java Vienna Meetup history
-- This script assumes events already exist in the database with their meetup_id

-- Temporary function to get or create speaker
CREATE OR REPLACE FUNCTION get_or_create_speaker(
    p_name VARCHAR,
    p_github_handle VARCHAR,
    p_bio TEXT DEFAULT NULL
) RETURNS BIGINT AS $$
DECLARE
    v_speaker_id BIGINT;
BEGIN
    -- Try to find existing speaker by name
    SELECT id INTO v_speaker_id FROM speaker WHERE name = p_name LIMIT 1;

    -- If not found, create new speaker
    IF v_speaker_id IS NULL THEN
        INSERT INTO speaker (name, bio, profile_pic_url, github_handle, active, created_at, updated_at)
        VALUES (
            p_name,
            COALESCE(p_bio, 'Speaker at Java Vienna Meetup'),
            CASE
                WHEN p_github_handle IS NOT NULL THEN 'https://github.com/' || p_github_handle || '.png'
                ELSE NULL
            END,
            p_github_handle,
            true,
            NOW(),
            NOW()
        )
        RETURNING id INTO v_speaker_id;
    END IF;

    RETURN v_speaker_id;
END;
$$ LANGUAGE plpgsql;

-- Temporary function to create talk and link speaker
CREATE OR REPLACE FUNCTION create_talk_with_speaker(
    p_event_id BIGINT,
    p_title VARCHAR,
    p_speaker_id BIGINT,
    p_order_index INT DEFAULT 0
) RETURNS BIGINT AS $$
DECLARE
    v_talk_id BIGINT;
BEGIN
    -- Create talk
    INSERT INTO talk (title, description, duration_minutes, order_index, event_id, talk_language, slides_language, created_at, updated_at)
    VALUES (p_title, NULL, 45, p_order_index, p_event_id, 'en', 'en', NOW(), NOW())
    RETURNING id INTO v_talk_id;

    -- Link speaker to talk
    INSERT INTO talk_speaker (talk_id, speaker_id) VALUES (v_talk_id, p_speaker_id);

    RETURN v_talk_id;
END;
$$ LANGUAGE plpgsql;

-- Start importing data
DO $$
DECLARE
    v_event_id BIGINT;
    v_speaker_id BIGINT;
    v_talk_id BIGINT;
BEGIN

-- 2025 Talks
--
-- -- June Meetup #2 - AWS Lambda Special: 2025-06-16
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '305897281';
-- IF v_event_id IS NOT NULL THEN
--     -- Vadym Kazulkin
--     v_speaker_id := get_or_create_speaker('Vadym Kazulkin', 'Vadym79', 'AWS Java Developer Advocate. Expert in Serverless Java and AWS Lambda optimization.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'High performance Serverless Java on AWS', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-06-16_java_serverless_springboot_aws/blob/main/High%20performance%20Serverless%20Java%20on%20AWS-AWS%20and%20Java%20User%20Group%20Vienna%202025.pdf', 'Slides', 0);
--
--     v_talk_id := create_talk_with_speaker(v_event_id, 'How to develop, run and optimize Spring Boot 3 application on AWS Lambda', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-06-16_java_serverless_springboot_aws/blob/main/How%20to%20develop%2C%20run%20and%20optimize%20Spring%20Boot%203%20application%20on%20AWS%20Lambda-AWS%20and%20Java%20User%20Group%20Vienna%202025.pdf', 'Slides', 0);
-- END IF;
--
-- -- June Meetup #1: 2025-06-02
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '305897255';
-- IF v_event_id IS NOT NULL THEN
--     -- Simon Gartner
--     v_speaker_id := get_or_create_speaker('Simon Gartner', NULL, 'Software engineer specializing in code modernization and OpenRewrite.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'OpenRewrite in a Nutshell: Scaling Upgrades with Practical Insights', v_speaker_id, 0);
--
--     -- Nacho Cougil
--     v_speaker_id := get_or_create_speaker('Nacho Cougil', 'icougil', 'Senior Software Engineer. TDD advocate and clean code enthusiast.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'how John started to like TDD (instead of hating it)', v_speaker_id, 1);
-- END IF;
--
-- -- May Meetup #2: 2025-05-19
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '306898838';
-- IF v_event_id IS NOT NULL THEN
--     -- Sebastian Kühnau
--     v_speaker_id := get_or_create_speaker('Sebastian Kühnau', 'SebastianKuehnau', 'Vaadin expert and full-stack Java developer.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Vaadin24 in the real world - Java Vienna Raffle', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-05-19_vaadin24-in-the-real-world', 'Source Code', 0);
--
--     -- Haoyi Li
--     v_speaker_id := get_or_create_speaker('Haoyi Li', 'lihaoyi', 'Creator of Mill build tool and Scala.js contributor.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Mill - Engineering a better Java Build Tool', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-05-19_mill-engineering-better-java-build-tool/blob/main/slides.pdf', 'Slides', 0);
-- END IF;
--
-- -- May Meetup #1: 2025-05-05
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '305897200';
-- IF v_event_id IS NOT NULL THEN
--     -- Kevin Watzal
--     v_speaker_id := get_or_create_speaker('Kevin Watzal', 'doompickaxe', 'JVM internals expert specializing in JVMTI and performance.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'JVMTI - JVM Tool Interface', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-05-05_jvmti-jvm_tool_interface/blob/master/slides-compressed.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-05-05_jvmti-jvm_tool_interface/', 'Source Code', 1);
--
--     -- Simon Schrottner
--     v_speaker_id := get_or_create_speaker('Simon Schrottner', 'aepfli', 'Cloud architect and OpenFeature contributor.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Fun with Flags! OpenFeature', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-05-05_Fun-With-Flags/blob/main/folien.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-05-05_Fun-With-Flags/', 'Source Code', 1);
-- END IF;
--
-- -- April Meetup: 2025-04-07
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '305897193';
-- IF v_event_id IS NOT NULL THEN
--     -- Christian Humer
--     v_speaker_id := get_or_create_speaker('Christian Humer', 'chumer', 'GraalVM architect and Truffle framework lead.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Truffle Metacompilation in Action', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-04-07_truffle_metacompilation_pedemo/blob/master/2025-04-Vienna.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-04-07_truffle_metacompilation_pedemo', 'PEDemo Code', 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-04-07_truffle_metacompilation_tinylang', 'Tinylang Code', 2);
--
--     -- Gerrit Grunwald
--     v_speaker_id := get_or_create_speaker('Gerrit Grunwald', 'HanSolo', 'JavaFX expert and creator of multiple open source UI libraries.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Trash Talk - Exploring the JVM memory management', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-04-07_trashtalk_jvm_garbage_collectors/blob/main/TrashTalk_GerritGrunwald.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-04-07_trashtalk_jvm_garbage_collectors', 'Source Code', 1);
-- END IF;
--
-- -- March Meetup: 2025-03-17
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '305897191';
-- IF v_event_id IS NOT NULL THEN
--     -- Michael Riedmann
--     v_speaker_id := get_or_create_speaker('Michael Riedmann', 'mriedmann', 'Software architect and cloud native enthusiast.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Keycloak as your BaaS - from zero to hero', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-03-17_keycloak_as_a_BaaS/blob/main/2025-JavaVienna-Keycloak.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-03-17_keycloak_as_a_BaaS', 'Source Code', 1);
--
--     -- Ed Burns
--     v_speaker_id := get_or_create_speaker('Ed Burns', 'edburns', 'Jakarta EE specification lead and Azure Java advocate.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Trustworthy Enterprise AI in your IDE', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-03-17_trustworthy_enterprise_ai/blob/main/20250317-eb-7084-trusted-ai-favorite-ide-java-vienna-meetup.pdf', 'Slides', 0);
-- END IF;
--
-- -- February Meetup: 2025-02-24
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '305897185';
-- IF v_event_id IS NOT NULL THEN
--     -- Jakob Fiegerl
--     v_speaker_id := get_or_create_speaker('Jakob Fiegerl', 'jakob-fiegerl', 'Software engineer and open source contributor.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'zero downtime monolith decomposition', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-02-24_zero-downtime-monolith-decomposition/blob/main/zero-downtime%20monolith%20decomposition.pdf', 'Slides', 0);
--
--     -- Siegfried Göschl
--     v_speaker_id := get_or_create_speaker('Siegfried Göschl', 'sgoeschl', 'Senior Java developer and Apache contributor.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Evil performance Testing', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-02-24_evil_performance_testing/blob/master/slides/evil-performance-testing.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-02-24_evil_performance_testing/', 'Source Code', 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-02-24_evil_performance_testing_springboot-httpbin', 'Sample App', 2);
-- END IF;
--
-- -- January Meetup: 2025-01-27
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '305515073';
-- IF v_event_id IS NOT NULL THEN
--     -- Philipp Seifert-Kehrer
--     v_speaker_id := get_or_create_speaker('Philipp Seifert-Kehrer', 'original-flipster69', 'Full-stack developer and microservices architect.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'How to optimize JPA: The SQL Police', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-01-27_sql-police/blob/master/2025-01-27_Java-meetup-Philipp_sql-police.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-01-27_sql-police', 'Source Code', 1);
--
--     -- Dominik Dorn
--     v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'The power of Graal: Using JavaScript, Python and WebAssembly in your Java Apps', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2025-01-27_graalvm_polyglot/blob/main/presentation/presentation.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2025-01-27_graalvm_polyglot', 'Source Code', 1);
-- END IF;
--
-- -- 2024 Talks
--
-- -- November Meetup #2: 2024-11-25
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383014';
-- IF v_event_id IS NOT NULL THEN
--     -- Adam Bien
--     v_speaker_id := get_or_create_speaker('Adam Bien', 'AdamBien', 'Java Champion, architect, and author. Expert in Jakarta EE and microservices.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Pure, "No Dependencies" Java LLM Integration', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-11-25_java_llm', 'Source Code', 0);
--
--     v_talk_id := create_talk_with_speaker(v_event_id, 'The Only Reasonable Way To Test Your (Micro) Services', v_speaker_id, 1);
-- END IF;
--
-- -- November Meetup #1: 2024-11-11
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383012';
-- IF v_event_id IS NOT NULL THEN
--     -- Siegfried Göschl
--     v_speaker_id := get_or_create_speaker('Siegfried Göschl', 'sgoeschl', 'Senior Java developer and Apache contributor.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Everything You Always Wanted To Know About OpenAPI', v_speaker_id, 0);
--
--     -- Damjan Gjurovski
--     v_speaker_id := get_or_create_speaker('Damjan Gjurovski', 'DamjanGjurovski', 'Software engineer specializing in distributed systems.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'API First revisited - where did we take a left turn?', v_speaker_id, 1);
-- END IF;
--
-- -- October Meetup: 2024-10-21
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383008';
-- IF v_event_id IS NOT NULL THEN
--     -- Milan Gogic
--     v_speaker_id := get_or_create_speaker('Milan Gogic', 'GogicM', 'Backend developer and Spring framework expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Messaging with Spring - ActiveMQ vs. RabbitMQ', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-10-21_messaging_activemq_rabbitmq/blob/master/ActiveMQ%20RabbitMq%20With%20spring%20Presentation%20PP-1.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-10-21_messaging_activemq_rabbitmq/', 'Source Code', 1);
--
--     -- Damjan Gjurovski
--     v_speaker_id := get_or_create_speaker('Damjan Gjurovski', 'DamjanGjurovski', 'Software engineer specializing in distributed systems.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Contract Testing in Java', v_speaker_id, 1);
-- END IF;
--
-- -- September Meetup: 2024-09-30
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383006';
-- IF v_event_id IS NOT NULL THEN
--     -- Jakob Durstberger
--     v_speaker_id := get_or_create_speaker('Jakob Durstberger', 'JDurstberger', 'Clean code advocate and software craftsman.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'The beauty of Event-Sourcing', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-09-30_beauty_of_eventsourcing/blob/main/The%20Beauty%20of%20Event%20Sourcing.pdf', 'Slides', 0);
--
--     -- Andreas Grill
--     v_speaker_id := get_or_create_speaker('Andreas Grill', 'andreasgrill', 'Software architect and DevOps practitioner.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Event Sourcing with Axon Framework', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-09-30_axon-framework-sample/blob/main/java_meetup_240930_axon_livecoding.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-09-30_axon-framework-sample/', 'Source Code', 1);
-- END IF;
--
-- -- June Meetup #2: 2024-06-24
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383004';
-- IF v_event_id IS NOT NULL THEN
--     -- Damjan Gjurovski
--     v_speaker_id := get_or_create_speaker('Damjan Gjurovski', 'DamjanGjurovski', 'Software engineer specializing in distributed systems.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Is your spring boot application in Kubernetes secure?', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-06-24_spring_boot_k8s_security/blob/main/2024-06-24-java-meetup-is-your-app-secure.pdf', 'Slides', 0);
--
--     -- Tagir Valeev
--     v_speaker_id := get_or_create_speaker('Tagir Valeev', 'amaembo', 'IntelliJ IDEA developer and Java expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Have you ever considered just not writing bugs?', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-06-24_less_bugs/blob/main/lessbugs_vienna.pdf', 'Slides', 0);
-- END IF;
--
-- -- June Meetup #1: 2024-06-03
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383003';
-- IF v_event_id IS NOT NULL THEN
--     -- Catherine Easdon
--     v_speaker_id := get_or_create_speaker('Catherine Easdon', 'cattius', 'Developer advocate and community builder.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Privacy leaks beyond the class-level: protecting personal data', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-06-03_privacy_leaks/blob/main/privacy-leaks.pdf', 'Slides', 0);
--
--     -- Hans-Peter Grahsl
--     v_speaker_id := get_or_create_speaker('Hans-Peter Grahsl', 'hpgrahsl', 'MongoDB developer advocate and Kafka Connect expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Change Data Capturing', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-06-03_CDC_Debezium/blob/main/CDC_with_Debezium_ViennaJUG__1_.pdf', 'Slides', 0);
-- END IF;
--
-- -- May Meetup "Venkat Edition": 2024-05-06
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383001';
-- IF v_event_id IS NOT NULL THEN
--     -- Venkat Subramaniam
--     v_speaker_id := get_or_create_speaker('Venkat Subramaniam', 'venkats', 'Award-winning author, founder of Agile Developer, and international speaker.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Design Patterns Revisited in Modern Java', v_speaker_id, 0);
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Know your Java?', v_speaker_id, 1);
-- END IF;
--
-- -- April Meetup #2: 2024-04-17
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '300027723';
-- IF v_event_id IS NOT NULL THEN
--     -- Ed Burns
--     v_speaker_id := get_or_create_speaker('Ed Burns', 'edburns', 'Jakarta EE specification lead and Azure Java advocate.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Prepare for Jakarta EE11', v_speaker_id, 0);
--     v_talk_id := create_talk_with_speaker(v_event_id, 'AI Talk', v_speaker_id, 1);
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Developer Career Masterplan', v_speaker_id, 2);
-- END IF;
--
-- -- April Meetup #1: 2024-04-08
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298383065';
-- IF v_event_id IS NOT NULL THEN
--     -- Christian Beikov (note: GitHub should be beikov, not mnohe)
--     v_speaker_id := get_or_create_speaker('Christian Beikov', 'beikov', 'Hibernate team member and Blaze-Persistence creator.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Deep dive into Hibernate ORM 6.4 features', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-04-08_hibernate_6.4_quarkus_insights/blob/main/Deep%20dive%20into%20Hibernate%20ORM%206.4%20features.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-04-08_hibernate_6.4_quarkus_insights', 'Source Code', 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'VIDEO', 'https://www.youtube.com/watch?v=QS4nT6ffVRA&t=9s&pp=ygUQcXVhcmt1cyBpbnNpZ2h0cw%3D%3D', 'Video 1', 2);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'VIDEO', 'https://www.youtube.com/watch?v=0Z84qAEzoZg&pp=ygUQcXVhcmt1cyBpbnNpZ2h0cw%3D%3D', 'Video 2', 3);
--
--     -- Ionut Balosin
--     v_speaker_id := get_or_create_speaker('Ionut Balosin', 'ionutbalosin', 'Software architect specializing in JVM performance and optimization.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'JVM Performance Comparison for JDK 21', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-04-08_jvm-performance-benchmarks/blob/main/JVM-Performance-Comparison-JDK21.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-04-08_jvm-performance-benchmarks', 'Source Code', 1);
-- END IF;
--
-- -- March Meetup: 2024-03-11
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298382998';
-- IF v_event_id IS NOT NULL THEN
--     -- Max Noe
--     v_speaker_id := get_or_create_speaker('Max Noe', 'mnohe', 'Software engineer and distributed systems expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Extend your app securely', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-03-11_signed-spi-example', 'Source Code', 0);
--
--     -- Christian Heitzmann
--     v_speaker_id := get_or_create_speaker('Christian Heitzmann', NULL, 'Software architect and Java expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Parallele Programmierung in Java', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-03-11_parallele_programmierung/blob/main/slides/parallel_programming_in_java_2024_03_11___without_overlays.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-03-11_parallele_programmierung/', 'Source Code', 1);
-- END IF;
--
-- -- February Meetup: 2024-02-12
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '298382990';
-- IF v_event_id IS NOT NULL THEN
--     -- Marco Sussitz
--     v_speaker_id := get_or_create_speaker('Marco Sussitz', 'ReneThu', 'Backend developer and microservices architect.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Debugging a debugger', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-02-12_JavaDebuggingExample/blob/main/Debugging_a_debugger_vienna.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-02-12_JavaDebuggingExample', 'Source Code', 1);
--
--     -- Damjan Gjurovski
--     v_speaker_id := get_or_create_speaker('Damjan Gjurovski', 'DamjanGjurovski', 'Software engineer specializing in distributed systems.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Choosing the Right Tool: A Comparative Look at gRPC, REST, and GraphQL', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://raw.githubusercontent.com/JavaVienna/2024-02-12_graphql_rest_grpc/main/java-rest-graphql-grpc.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-02-12_graphql_rest_grpc/tree/main', 'Source Code', 1);
-- END IF;
--
-- -- January Meetup: 2024-01-08
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '296033487';
-- IF v_event_id IS NOT NULL THEN
--     -- Anca Ghenade
--     v_speaker_id := get_or_create_speaker('Anca Ghenade', 'tinyg210', 'Software engineer and quality assurance expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'TestContainers, Localstack + Spring', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-01-08_Slides/blob/main/Taming%20and%20Testing%20the%20Cloud%20Environment%20for%20your%20Java%20apps.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-01-08_testcontainers-shipment-list-cloud-pods', 'Cloud Pods Code', 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-01-08_testcontainers-shipment-list-demo', 'Demo Code', 2);
--
--     -- Dominik Dorn
--     v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Java 21', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2024-01-08_Slides/blob/main/whatsnewinjava-17to21.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2024-01-08_WhatsNewInJava21', 'Source Code', 1);
-- END IF;
--
-- -- Continue with 2023 and older events...
-- -- (I'll continue with more recent events for now, but the pattern is the same)
--
-- -- December 2023: 2023-12-04
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '296033339';
-- IF v_event_id IS NOT NULL THEN
--     -- Stephan Belks and Andrew Poulter
--     v_speaker_id := get_or_create_speaker('Stephan Belks', 'belks', 'Performance engineer and profiling expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'OS Profiling & code improvements', v_speaker_id, 0);
--     -- Also add Andrew Poulter as co-speaker
--     v_speaker_id := get_or_create_speaker('Andrew Poulter', 'AJPoulter', 'Software engineer and performance specialist.');
--     INSERT INTO talk_speaker (talk_id, speaker_id) VALUES (v_talk_id, v_speaker_id);
--
--     -- Adam Bien
--     v_speaker_id := get_or_create_speaker('Adam Bien', 'AdamBien', 'Java Champion, architect, and author. Expert in Jakarta EE and microservices.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Reasonable Cloud Practices with Java @ AWS', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-12-04_reasonable_cloud_practices/blob/master/reasonable-cloud-practices.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-12-04_reasonable_cloud_practices', 'Source Code', 1);
-- END IF;
--
-- -- November Meetup: 2023-11-13
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '296033336';
-- IF v_event_id IS NOT NULL THEN
--     -- Kilian Schröder
--     v_speaker_id := get_or_create_speaker('Kilian Schröder', 'kilianschroed', 'Keycloak and Quarkus expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Keycloak.X & quarkus', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-11-13_quarkus_keycloak/blob/main/java_meetup_11_2023.pdf', 'Slides', 0);
--
--     -- Damjan Gjurovski
--     v_speaker_id := get_or_create_speaker('Damjan Gjurovski', 'DamjanGjurovski', 'Software engineer specializing in distributed systems.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Java containerization deep dive', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-11-13_java_containerization_deep_dive/blob/main/java-containerisation.pdf', 'Slides', 0);
-- END IF;
--
-- -- October Meetup: 2023-10-23
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '296033325';
-- IF v_event_id IS NOT NULL THEN
--     -- Igor Pernek
--     v_speaker_id := get_or_create_speaker('Igor Pernek', 'igorper', 'Distributed systems engineer and Kafka expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Kafka: Distributed Workload Scheduler', v_speaker_id, 0);
--
--     -- Sebastian Daschner
--     v_speaker_id := get_or_create_speaker('Sebastian Daschner', 'sdaschner', 'Java Champion, Developer Advocate, and cloud-native expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'CLIs with Java, Quarkus, PicoCLI', v_speaker_id, 1);
-- END IF;
--
-- -- September Meetup: 2023-09-25
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '295903398';
-- IF v_event_id IS NOT NULL THEN
--     -- Andreas Grill and Gerhard Hipfinger
--     v_speaker_id := get_or_create_speaker('Andreas Grill', 'andreasgrill', 'Software architect and DevOps practitioner.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Event-Driven Architecture aka. 7 years with Axon Framework', v_speaker_id, 0);
--     -- Add co-speaker
--     v_speaker_id := get_or_create_speaker('Gerhard Hipfinger', 'nano4711', 'Software architect and Axon Framework expert.');
--     INSERT INTO talk_speaker (talk_id, speaker_id) VALUES (v_talk_id, v_speaker_id);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-09-25_axon/blob/main/open200_SevenYearsWithAxonFramework.pdf', 'Slides', 0);
--
--     -- Philipp Seifert-Kehrer
--     v_speaker_id := get_or_create_speaker('Philipp Seifert-Kehrer', 'original-flipster69', 'Full-stack developer and microservices architect.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'The beauty of the monolith', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-09-25_beauty_of_the_monolith/blob/main/mono_good_micro_bad.pdf', 'Slides', 0);
-- END IF;
--
-- -- June Meetup #2: 2023-06-26
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '293018565';
-- IF v_event_id IS NOT NULL THEN
--     -- Damjan Gjurovski
--     v_speaker_id := get_or_create_speaker('Damjan Gjurovski', 'DamjanGjurovski', 'Software engineer specializing in distributed systems.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Microservice communication done right', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-06-26_microservice_communication_done_right/blob/main/Microservice-communication-done-right-2023-06-26-java-meetup-Damjan.pdf', 'Slides', 0);
--
--     -- Georg Pirklbauer
--     v_speaker_id := get_or_create_speaker('Georg Pirklbauer', 'pirgeo', 'Observability engineer and OpenTelemetry expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Modern observability with OpenTelemetry', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-06-26_opentracing_gs-accessing-data-mysql/blob/main/slides_java-meetup-06-23-otel.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-06-26_opentracing_gs-accessing-data-mysql', 'Source Code', 1);
-- END IF;
--
-- -- June Meetup #1: 2023-06-05
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '292086264';
-- IF v_event_id IS NOT NULL THEN
--     -- Gregor Jarisch
--     v_speaker_id := get_or_create_speaker('Gregor Jarisch', 'ginccc', 'AI and conversational systems expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'E.D.D.I. - Conversational AI Middleware mit Quarkus', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-06-05_EDDI_Conversational_AI/blob/main/EDDI_5_chatGPT_quarkus_java_meetup.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-06-05_EDDI_Conversational_AI', 'Source Code', 1);
--
--     -- Onur Kasimlar
--     v_speaker_id := get_or_create_speaker('Onur Kasimlar', 'okasimlar', 'Cloud native developer and Kubernetes expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Quarkus + Kubernetes', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/domdorn/2023-06-05_quarkus-opentelemetry/blob/main/QUARKUS_KUBERNETES.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-06-05_quarkus-kubernetes', 'Quarkus+K8s Code', 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/domdorn/2023-06-05_quarkus-opentelemetry', 'Quarkus+OpenTelemetry Code', 2);
-- END IF;
--
-- -- May Meetup: 2023-05-15
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '292086252';
-- IF v_event_id IS NOT NULL THEN
--     -- Timea Turdean
--     v_speaker_id := get_or_create_speaker('Timea Turdean', 'timea-solid', 'Web3 developer and Solid framework expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Solid: Foundation of Web3.0 for Java Devs', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-05-15_solid-client-java/blob/main/Final%20-%20Solid%20at%20JSUG%20Vienna%202023.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-05-15_solid-client-java', 'Source Code', 1);
--
--     -- Rainer Hahnekamp
--     v_speaker_id := get_or_create_speaker('Rainer Hahnekamp', 'rainerhahnekamp', 'Angular GDE and frontend architecture expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'GraalVM & Spring Boot 3', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-05-15_graal-vienna/blob/main/GraalVM.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-05-15_graal-spring-vienna', 'Spring Code', 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-05-15_graal-vienna', 'GraalVM Code', 2);
-- END IF;
--
-- -- April Meetup: 2023-04-24
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '292086242';
-- IF v_event_id IS NOT NULL THEN
--     -- Maximilian Göke
--     v_speaker_id := get_or_create_speaker('Maximilian Göke', 'magoeke', 'REST API and HATEOAS expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'HATEOAS – Können REST-APIs Geschichten erzählen?', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-04-24_hateoas/blob/main/20230424_HATEOAS.pdf', 'Slides', 0);
--
--     -- Milen Dyankov
--     v_speaker_id := get_or_create_speaker('Milen Dyankov', 'azzazzel', 'Software architect and Axon Framework expert.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Location Transparency', v_speaker_id, 1);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-04-24_axonq_location_transparency/blob/main/Location_transparency_03.pdf', 'Slides', 0);
-- END IF;
--
-- -- March Meetup: 2023-03-06
-- SELECT id INTO v_event_id FROM event WHERE meetup_id = '289492548';
-- IF v_event_id IS NOT NULL THEN
--     -- Erich Stadler
--     v_speaker_id := get_or_create_speaker('Erich Stadler', 'infrasoft-erich-stadler', 'Full-stack developer specializing in Angular and Spring Boot.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Angular ❤️ Spring Boot', v_speaker_id, 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-03-06_angular_loves_spring_boot/blob/develop/Angular%20loves%20Spring%20Boot%20(Java%20Meetup).pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-03-06_angular_loves_spring_boot', 'Source Code', 1);
--
--     -- Klaus Unger and Christoph Kober
--     v_speaker_id := get_or_create_speaker('Klaus Unger', 'KlausUnger', 'Database expert and jOOQ enthusiast.');
--     v_talk_id := create_talk_with_speaker(v_event_id, 'Various ways to jOOQ', v_speaker_id, 1);
--     -- Add co-speaker
--     v_speaker_id := get_or_create_speaker('Christoph Kober', 'Kamaruni', 'Software engineer and jOOQ practitioner.');
--     INSERT INTO talk_speaker (talk_id, speaker_id) VALUES (v_talk_id, v_speaker_id);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2023-03-06_various_ways_to_jOOQ/blob/master/Various%20Ways%20to%20jOOQ.pdf', 'Slides', 0);
--     INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2023-03-06_various_ways_to_jOOQ', 'Source Code', 1);
-- END IF;

-- 2022 Talks

-- December Meetup: 2022-12-05
SELECT id INTO v_event_id FROM event WHERE meetup_id = '287658687';
IF v_event_id IS NOT NULL THEN
    -- Sebastian Daschner
    v_speaker_id := get_or_create_speaker('Sebastian Daschner', 'sdaschner', 'Java Champion, Developer Advocate, and cloud-native expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Logging Considered Harmful?', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-12-05_logging_considered_harmful/tree/main/logging-considered-harmful', 'Slides', 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/javavienna/2022-12-05_quarkus-logging-comparison', 'Source Code', 1);

    -- Philipp Krenn
    v_speaker_id := get_or_create_speaker('Philipp Krenn', 'xeraa', 'Developer advocate at Elastic, specializing in observability and security.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'OpenTelemetry for Java', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-12-05_opentelemetry_for_java/blob/main/on-the-bleeding-edge-of-open-telemetry.pdf', 'Slides', 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/javavienna/2022-12-05_opentelemetry_for_java_code', 'Source Code', 1);
END IF;

-- November Meetup: 2022-11-07
SELECT id INTO v_event_id FROM event WHERE meetup_id = '287658656';
IF v_event_id IS NOT NULL THEN
    -- Rudy De Busscher
    v_speaker_id := get_or_create_speaker('Rudy De Busscher', 'rdebusscher', 'Jakarta EE expert and Payara team member.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'JSF is still alive', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-11-07_JSF_is_still_alive/blob/master/Faces4.0/jsf-alive.pdf', 'Slides', 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2022-11-07_JSF_is_still_alive/tree/master/Faces4.0', 'Source Code', 1);

    -- Stefan Zaufl
    v_speaker_id := get_or_create_speaker('Stefan Zaufl', 'StefanZaufl', 'Spring Boot and OpenShift expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Spring Boot µService + CI/CD @ Openshift', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-11-07_spring_boot_microservice_openshift/blob/main/Entwicklung%20eines%20Microservices%20auf%20OpenShift%20mit%20Spring%20Boot%20-%20simplified.pdf', 'Slides', 0);
END IF;

-- October Meetup: 2022-10-03
SELECT id INTO v_event_id FROM event WHERE meetup_id = '287658623';
IF v_event_id IS NOT NULL THEN
    -- Philipp Krenn
    v_speaker_id := get_or_create_speaker('Philipp Krenn', 'xeraa', 'Developer advocate at Elastic, specializing in observability and security.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Java under the Hood of Elasticsearch', v_speaker_id, 0);

    -- Dominik Dorn
    v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Look Ma'', I made a Website!: Keycloak, Meetup, Quarkus, Wordpress', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-10-03_keycloak-meetup-idp/blob/main/2022-10-03_keycloak_meetup_quarkus_wordpress.pdf', 'Slides', 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2022-10-03_keycloak-meetup-idp', 'Source Code', 1);
END IF;

-- September Meetup: 2022-10-05 (Note: URL says 10-05 but likely meant 09-05)
SELECT id INTO v_event_id FROM event WHERE meetup_id = '287658572';
IF v_event_id IS NOT NULL THEN
    -- Stephan Prantl
    v_speaker_id := get_or_create_speaker('Stephan Prantl', 'stephanprantl', 'Software architect specializing in hexagonal architecture.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Hexagonical Arch & Architecture Testing', v_speaker_id, 0);

    -- Stephan Kraft
    v_speaker_id := get_or_create_speaker('Stephan Kraft', NULL, 'Security expert specializing in OIDC and Keycloak.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Securing Quarkus Apps with OIDC and Keycloak', v_speaker_id, 1);
END IF;

-- August Meetup: 2022-08-04
SELECT id INTO v_event_id FROM event WHERE meetup_id = '286732982';
IF v_event_id IS NOT NULL THEN
    -- Kirk Pepperdine
    v_speaker_id := get_or_create_speaker('Kirk Pepperdine', 'kcpeppe', 'Java performance expert and JVM tuning specialist.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Java Performance', v_speaker_id, 0);

    -- Christian Beikov
    v_speaker_id := get_or_create_speaker('Christian Beikov', 'beikov', 'Hibernate team member and Blaze-Persistence creator.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Hibernate/Blaze Persistence', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-08-04_hibernate_blaze_persistence/blob/main/2022-08-05_hibernate6-220805142453-2136847b.pdf', 'Slides', 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2022-08-04_hibernate6', 'Source Code', 1);
END IF;

-- June Meetup: 2022-06-27
SELECT id INTO v_event_id FROM event WHERE meetup_id = '285439520';
IF v_event_id IS NOT NULL THEN
    -- Jan Stępień
    v_speaker_id := get_or_create_speaker('Jan Stępień', 'jstepien', 'Functional programming and property-based testing expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Property-based testing with Java', v_speaker_id, 0);

    -- Philipp Krenn
    v_speaker_id := get_or_create_speaker('Philipp Krenn', 'xeraa', 'Developer advocate at Elastic, specializing in observability and security.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'log4Shell', v_speaker_id, 1);
END IF;

-- May Meetup: 2022-05-30
SELECT id INTO v_event_id FROM event WHERE meetup_id = '285818563';
IF v_event_id IS NOT NULL THEN
    -- Ionut Balosin
    v_speaker_id := get_or_create_speaker('Ionut Balosin', 'ionutbalosin', 'Software architect specializing in JVM performance and optimization.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'faster JVM start-up techniques', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-05-30_faster-jvm-start-up-techniques/blob/main/Techniques-for-a-faster-JVM-start-up.pdf', 'Slides', 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2022-05-30_faster-jvm-start-up-techniques', 'Source Code', 1);

    -- Stefan Baumgartner
    v_speaker_id := get_or_create_speaker('Stefan Baumgartner', 'ddprrt', 'TypeScript expert and Rust enthusiast.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Rust for Java developers', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022_05_30_rust_for_java_developers/blob/main/rust-for-java-developers_compressed.pdf', 'Slides', 0);
END IF;

-- April Meetup: 2022-04-25
SELECT id INTO v_event_id FROM event WHERE meetup_id = '284523507';
IF v_event_id IS NOT NULL THEN
    -- Jan Kotek
    v_speaker_id := get_or_create_speaker('Jan Kotek', 'jankotek', 'MapDB creator and open source developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'MapDB + OpenSource Career', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-04-25_mapdb_opensource_developer/blob/main/mapdb%20meetup.pdf', 'Slides', 0);

    -- Matthias Seidemann
    v_speaker_id := get_or_create_speaker('Matthias Seidemann', 'matthiasseidemann', 'Backend engineer at Willhaben.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Using Kafka&Opensearch at Willhaben', v_speaker_id, 1);
END IF;

-- March Meetup: 2022-03-28
SELECT id INTO v_event_id FROM event WHERE meetup_id = '284091597';
IF v_event_id IS NOT NULL THEN
    -- Christian Beikov
    v_speaker_id := get_or_create_speaker('Christian Beikov', 'beikov', 'Hibernate team member and Blaze-Persistence creator.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Hibernate 6', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2022-03-28_hibernate6/blob/main/2022-03-29_hibernate6-220329095704.pdf', 'Slides', 0);

    -- Ed Burns
    v_speaker_id := get_or_create_speaker('Ed Burns', 'edburns', 'Jakarta EE specification lead and Azure Java advocate.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Java/JakartaEE @ Azure', v_speaker_id, 1);
END IF;

-- 2021 Talks

-- November Meetup: 2021-11-15
SELECT id INTO v_event_id FROM event WHERE meetup_id = '281830308';
IF v_event_id IS NOT NULL THEN
    -- Gergö Barany
    v_speaker_id := get_or_create_speaker('Gergö Barany', 'gergo-', 'GraalVM compiler engineer and optimization expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'GraalVM: What''s new, what''s still great in GraalVM 21.3', v_speaker_id, 0);

    -- Andreas Grabner
    v_speaker_id := get_or_create_speaker('Andreas Grabner', 'grabnerandi', 'DevOps activist and performance engineering expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Distributed Performance Challenges', v_speaker_id, 1);
END IF;

-- October Meetup: 2021-10-18
SELECT id INTO v_event_id FROM event WHERE meetup_id = '280658091';
IF v_event_id IS NOT NULL THEN
    -- Marko Jurišić
    v_speaker_id := get_or_create_speaker('Marko Jurišić', NULL, 'Security architect specializing in Keycloak and authentication.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Securing the Monolith with Keycloak', v_speaker_id, 0);

    -- Dominik Dorn
    v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Whats new in Java', v_speaker_id, 1);
END IF;

-- May Meetup: 2021-05-20
SELECT id INTO v_event_id FROM event WHERE meetup_id = '277997503';
IF v_event_id IS NOT NULL THEN
    -- Alexander Rothe
    v_speaker_id := get_or_create_speaker('Alexander Rothe', NULL, 'Software engineer and CI/CD specialist.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Release early, release often!', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2021-05-20_triple_jug/blob/main/210520_Triple-JUG_Alexander-Rothe.pdf', 'Slides', 0);

    -- Javid Asgarov
    v_speaker_id := get_or_create_speaker('Javid Asgarov', 'asgarov1', 'Software developer and Spring framework expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Spring tricks', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2021-05-20_triple_jug/blob/main/210520_Triple-JUG_Javid-Asgarov.pdf', 'Slides', 0);

    -- Donato Wolfisberg
    v_speaker_id := get_or_create_speaker('Donato Wolfisberg', 'SirCremefresh', 'Cloud native developer and Kubernetes expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Kubernetes Operators with Java', v_speaker_id, 2);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2021-05-20_triple_jug/blob/main/210520_Triple-JUG_Donato-Wolfisberg.pdf', 'Slides', 0);
END IF;

-- 2020 Talks

-- March Meetup: 2020-03-02
SELECT id INTO v_event_id FROM event WHERE meetup_id = '263995797';
IF v_event_id IS NOT NULL THEN
    -- Philipp Lengauer
    v_speaker_id := get_or_create_speaker('Philipp Lengauer', 'plengauer', 'Performance engineer and JVM profiling expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Unbiased Allocation Profiling', v_speaker_id, 0);

    -- Philipp Krenn
    v_speaker_id := get_or_create_speaker('Philipp Krenn', 'xeraa', 'Developer advocate at Elastic, specializing in observability and security.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Tracing for Java Developers', v_speaker_id, 1);
END IF;

-- January Meetup: 2020-01-20
SELECT id INTO v_event_id FROM event WHERE meetup_id = '263596618';
IF v_event_id IS NOT NULL THEN
    -- Roland Kuhn
    v_speaker_id := get_or_create_speaker('Roland Kuhn', 'rkuhn', 'Former Akka tech lead and distributed systems expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'From Akka Persistence to Factory Automation', v_speaker_id, 0);
END IF;

-- 2019 Talks

-- December Meetup: 2019-12-16
SELECT id INTO v_event_id FROM event WHERE meetup_id = '263596528';
IF v_event_id IS NOT NULL THEN
    -- Bartosz Majsak
    v_speaker_id := get_or_create_speaker('Bartosz Majsak', 'bartoszmajsak', 'Developer productivity engineer at Red Hat, Istio contributor.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Let''s develop on Prod with Istio & Kubernetes', v_speaker_id, 0);

    -- Christian Beikov
    v_speaker_id := get_or_create_speaker('Christian Beikov', 'beikov', 'Hibernate team member and Blaze-Persistence creator.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Blaze-Persistence GraphQL Support', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2019-12-16_blaze_persistence_graphql/blob/main/2019-12-17_blaze-persistencegraphql-highperformancequeryingandrelaypagination16-191217075945.pdf', 'Slides', 0);
END IF;

-- November Meetup: 2019-11-25
SELECT id INTO v_event_id FROM event WHERE meetup_id = '263596491';
IF v_event_id IS NOT NULL THEN
    -- Thomas Höfferl
    v_speaker_id := get_or_create_speaker('Thomas Höfferl', NULL, 'Cloud architect and Spring Cloud expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Lightweight Feature Environments with Spring Cloud + Kubernetes', v_speaker_id, 0);

    -- Siegfried Göschl
    v_speaker_id := get_or_create_speaker('Siegfried Göschl', 'sgoeschl', 'Senior Java developer and Apache contributor.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Apache Freemarker', v_speaker_id, 1);
END IF;

-- October Meetup: 2019-10-21
SELECT id INTO v_event_id FROM event WHERE meetup_id = '263596418';
IF v_event_id IS NOT NULL THEN
    -- Richard Klavora
    v_speaker_id := get_or_create_speaker('Richard Klavora', 'klavoraraurea', 'Distributed systems engineer and Hazelcast expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Hazelcast Cloud', v_speaker_id, 0);

    -- Thorben Janssen
    v_speaker_id := get_or_create_speaker('Thorben Janssen', 'thjanssen', 'Hibernate expert and Java persistence specialist.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'JPA + jOOQ + FlyWay', v_speaker_id, 1);
END IF;

-- September Meetup: 2019-09-23
SELECT id INTO v_event_id FROM event WHERE meetup_id = '263596370';
IF v_event_id IS NOT NULL THEN
    -- Thomas Wuerthinger
    v_speaker_id := get_or_create_speaker('Thomas Wuerthinger', 'thomaswue', 'GraalVM architect and JVM researcher.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Maximizing Performance with GraalVM: Java + Scala!', v_speaker_id, 0);
END IF;

-- June Meetup: 2019-06-24
SELECT id INTO v_event_id FROM event WHERE meetup_id = '261610117';
IF v_event_id IS NOT NULL THEN
    -- Lars Röwekamp
    v_speaker_id := get_or_create_speaker('Lars Röwekamp', 'mobileLarson', 'Software architect and microservices expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Spaß mit Microservices: Transaktionen', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2019-06-24_microservices_transactions/blob/main/se_microservices_tx.pdf', 'Slides', 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2019-06-24_awesome-workflow-engines', 'Workflow Engines', 1);

    -- Ionut Balosin
    v_speaker_id := get_or_create_speaker('Ionut Balosin', 'ionutbalosin', 'Software architect specializing in JVM performance and optimization.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Demystifying Java Language Features 9 - 11', v_speaker_id, 1);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'SLIDES', 'https://github.com/JavaVienna/2019-06-24_demystifying_java_lang_features_9_11/blob/main/Demystifying-the-most-significant-Java-language-features-from-9-to-11.pdf', 'Slides', 0);
END IF;

-- March Meetup: 2019-03-25
SELECT id INTO v_event_id FROM event WHERE meetup_id = '259698040';
IF v_event_id IS NOT NULL THEN
    -- Adam Eri
    v_speaker_id := get_or_create_speaker('Adam Eri', 'eriadam', 'Software architect specializing in graph databases.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'A BIM collaboration platform using Neo4j and JAVA microservices', v_speaker_id, 0);

    -- Dominik Dorn
    v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Project Quarkus: Kubernetes Native Java stack tailored for GraalVM', v_speaker_id, 1);
END IF;

-- Februar Meetup: 2019-02-05
SELECT id INTO v_event_id FROM event WHERE meetup_id = '258589706';
IF v_event_id IS NOT NULL THEN
    -- Henning Schwentner
    v_speaker_id := get_or_create_speaker('Henning Schwentner', 'hschwentner', 'Domain-Driven Design expert and software architect.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'It''s all about the domain, honey - Fachliche Architektur für Java mit DDD', v_speaker_id, 0);
END IF;

-- January Meetup: 2019-01-21
SELECT id INTO v_event_id FROM event WHERE meetup_id = '257901159';
IF v_event_id IS NOT NULL THEN
    -- Marco Behler
    v_speaker_id := get_or_create_speaker('Marco Behler', NULL, 'Spring Boot expert and software trainer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Spring Boot: Autoconfiguration: Hintern den Kulissen', v_speaker_id, 0);

    -- Erich Stadler
    v_speaker_id := get_or_create_speaker('Erich Stadler', 'infrasoft-erich-stadler', 'Full-stack developer specializing in Angular and Spring Boot.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Spring Boot: Testing', v_speaker_id, 1);
END IF;

-- 2018 Talks

-- December Meetup: 2018-12-03
SELECT id INTO v_event_id FROM event WHERE meetup_id = '256644900';
IF v_event_id IS NOT NULL THEN
    -- Christian Beikov
    v_speaker_id := get_or_create_speaker('Christian Beikov', 'beikov', 'Hibernate team member and Blaze-Persistence creator.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Entity Views - Not your father''s DTOs', v_speaker_id, 0);

    -- Siegfried Göschl
    v_speaker_id := get_or_create_speaker('Siegfried Göschl', 'sgoeschl', 'Senior Java developer and Apache contributor.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Kickstart your Gatling Performance Testing', v_speaker_id, 1);
END IF;

-- October Meetup: 2018-10-05
SELECT id INTO v_event_id FROM event WHERE meetup_id = '255117706';
IF v_event_id IS NOT NULL THEN
    -- Sebastian Daschner
    v_speaker_id := get_or_create_speaker('Sebastian Daschner', 'sdaschner', 'Java Champion, Developer Advocate, and cloud-native expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Cloud Native, Service-Meshed Java Enterprise With Istio', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'Bulletproof Java Enterprise Applications for The Hard Production Life', v_speaker_id, 1);
END IF;

-- September Meetup: 2018-09-17
SELECT id INTO v_event_id FROM event WHERE meetup_id = '254044447';
IF v_event_id IS NOT NULL THEN
    -- Matti Tahvonen
    v_speaker_id := get_or_create_speaker('Matti Tahvonen', 'mstahv', 'Vaadin developer advocate and Java UI expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Vaadin 10 Roadshow - Building modern web apps in Java', v_speaker_id, 0);

    -- Dominik Dorn
    v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Running Vaadin 10 on Play!Framework', v_speaker_id, 1);
END IF;

-- June Meetup: 2018-06-25
SELECT id INTO v_event_id FROM event WHERE meetup_id = '251748903';
IF v_event_id IS NOT NULL THEN
    -- Lukas (last name unknown)
    v_speaker_id := get_or_create_speaker('Lukas', NULL, 'API design expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'API on the leash', v_speaker_id, 0);

    -- Mark Struberg
    v_speaker_id := get_or_create_speaker('Mark Struberg', 'struberg', 'Apache Software Foundation member and Jakarta EE expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Jakarta EE and the road ahead', v_speaker_id, 1);
END IF;

-- May Meetup: 2018-05-28
SELECT id INTO v_event_id FROM event WHERE meetup_id = '247519494';
IF v_event_id IS NOT NULL THEN
    -- Venkat Subramaniam
    v_speaker_id := get_or_create_speaker('Venkat Subramaniam', 'venkats', 'Award-winning author, founder of Agile Developer, and international speaker.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Parallel and Asynchronous Programming with Streams and CompletableFuture', v_speaker_id, 0);
END IF;

-- April Meetup: 2018-04-16
SELECT id INTO v_event_id FROM event WHERE meetup_id = '248996149';
IF v_event_id IS NOT NULL THEN
    -- Dominik Dorn
    v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Quick Overview of Spring Boot 1.x', v_speaker_id, 0);

    -- Daniel Jahre
    v_speaker_id := get_or_create_speaker('Daniel Jahre', 'daja77', 'Software developer and graph database enthusiast.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Springs'' PetClinic with a Graph-Database (Neo4J)', v_speaker_id, 1);

    -- Dominik Dorn
    v_talk_id := create_talk_with_speaker(v_event_id, 'What''s new in Spring Boot 2', v_speaker_id, 2);
END IF;

-- February Meetup: 2018-02-26
SELECT id INTO v_event_id FROM event WHERE meetup_id = '247510527';
IF v_event_id IS NOT NULL THEN
    -- Daniel Pfeiffer
    v_speaker_id := get_or_create_speaker('Daniel Pfeiffer', 'dpfeiffer', 'Scala and Akka expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Intro Akka-Streams', v_speaker_id, 0);

    -- Siegfried Göschl
    v_speaker_id := get_or_create_speaker('Siegfried Göschl', 'sgoeschl', 'Senior Java developer and Apache contributor.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'AsciiDoc+PDF', v_speaker_id, 1);

    -- Dominik Dorn
    v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Event-Sourcing w/ Play! & Akka', v_speaker_id, 2);
END IF;

-- January Meetup: 2018-01-15
SELECT id INTO v_event_id FROM event WHERE meetup_id = '246397740';
IF v_event_id IS NOT NULL THEN
    -- Mark Struberg
    v_speaker_id := get_or_create_speaker('Mark Struberg', 'struberg', 'Apache Software Foundation member and Jakarta EE expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'The cool and the cruel of MicroServices', v_speaker_id, 0);
END IF;

-- 2017 Talks

-- October Meetup: 2017-10-23
SELECT id INTO v_event_id FROM event WHERE meetup_id = '243738078';
IF v_event_id IS NOT NULL THEN
    -- Peter Scheipl
    v_speaker_id := get_or_create_speaker('Peter Scheipl', NULL, 'Play Framework expert and software architect.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Play!@Craze', v_speaker_id, 0);
END IF;

-- June Meetup #2: 2017-06-26
SELECT id INTO v_event_id FROM event WHERE meetup_id = '240607494';
IF v_event_id IS NOT NULL THEN
    -- Andrei Dan
    v_speaker_id := get_or_create_speaker('Andrei Dan', 'andreidan', 'Distributed systems engineer and CrateDB contributor.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Intro to CrateDB: Distributed SQL & Search Database', v_speaker_id, 0);

    -- Marios Trivyzas
    v_speaker_id := get_or_create_speaker('Marios Trivyzas', 'matriv', 'Database migration expert and NoSQL specialist.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Migrating from SQL to NoSQL: Remedying the Challenges of Migrating Oracle/Postgres/SQL to MongoDB/NoSQL', v_speaker_id, 1);
END IF;

-- June Meetup #1: 2017-06-12
SELECT id INTO v_event_id FROM event WHERE meetup_id = '238559127';
IF v_event_id IS NOT NULL THEN
    -- Stephan Pelikan
    v_speaker_id := get_or_create_speaker('Stephan Pelikan', 'stephanpelikan', 'Business process management expert and Camunda specialist.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Camunda BPM', v_speaker_id, 0);

    -- Dominik Dorn
    v_speaker_id := get_or_create_speaker('Dominik Dorn', 'domdorn', 'Java Vienna organizer, Spring Boot expert, and Maven plugin developer.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Getting started with Akka', v_speaker_id, 1);
END IF;

-- May Meetup: 2017-05-08
SELECT id INTO v_event_id FROM event WHERE meetup_id = '238559105';
IF v_event_id IS NOT NULL THEN
    -- Daniel Pfeiffer
    v_speaker_id := get_or_create_speaker('Daniel Pfeiffer', 'dpfeiffer', 'Scala and Akka expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Event Sourcing using Akka on AWS', v_speaker_id, 0);
    INSERT INTO talk_resource (talk_id, resource_type, url, title, order_index) VALUES (v_talk_id, 'CODE', 'https://github.com/JavaVienna/2017-05-08_event-sourcing-aws-akka-showcase-java', 'Source Code', 0);

    -- Peter Palaga
    v_speaker_id := get_or_create_speaker('Peter Palaga', 'ppalaga', 'Build tools expert and Maven contributor.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Source Dependencies with Maven and Gradle', v_speaker_id, 1);
END IF;

-- April Meetup: 2017-04-03
SELECT id INTO v_event_id FROM event WHERE meetup_id = '238559087';
IF v_event_id IS NOT NULL THEN
    -- Roman Pickl
    v_speaker_id := get_or_create_speaker('Roman Pickl', 'rompic', 'Code quality expert and SonarQube specialist.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Continous Code Quality with the Sonar Ecosystem', v_speaker_id, 0);
END IF;

-- March Meetup: 2017-03-15
SELECT id INTO v_event_id FROM event WHERE meetup_id = '238381687';
IF v_event_id IS NOT NULL THEN
    -- Nicolas Frankel
    v_speaker_id := get_or_create_speaker('Nicolas Frankel', 'nfrankel', 'Developer advocate and Spring framework expert.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Spring Boot under the hood', v_speaker_id, 0);
END IF;

-- January Meetup: 2017-01-16
SELECT id INTO v_event_id FROM event WHERE meetup_id = '236378485';
IF v_event_id IS NOT NULL THEN
    -- Speaker unknown for ING-DiBa presentation
    v_speaker_id := get_or_create_speaker('ING-DiBa Team', NULL, 'Engineering team from ING-DiBa.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Model Driven Architecture & Design @ ING-DiBa', v_speaker_id, 0);
END IF;

-- 2016 Talks

-- December Meetup: 2016-12-05
SELECT id INTO v_event_id FROM event WHERE meetup_id = '235412579';
IF v_event_id IS NOT NULL THEN
    -- Speakers unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Microservices with the PlayFramework', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'Tools of the Trade', v_speaker_id, 1);
END IF;

-- November Meetup: 2016-11-14
SELECT id INTO v_event_id FROM event WHERE meetup_id = '234641121';
IF v_event_id IS NOT NULL THEN
    -- Christian Beikov (likely)
    v_speaker_id := get_or_create_speaker('Christian Beikov', 'beikov', 'Hibernate team member and Blaze-Persistence creator.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Blaze-Persistence for JPA', v_speaker_id, 0);

    -- Craftwork team
    v_speaker_id := get_or_create_speaker('Craftwork Team', NULL, 'Engineering team from Craftwork.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Case Study: Spring Framework at Craftwork', v_speaker_id, 1);
END IF;

-- October Meetup: 2016-10-10
SELECT id INTO v_event_id FROM event WHERE meetup_id = '234380365';
IF v_event_id IS NOT NULL THEN
    -- Speakers unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Intro to Kotlin', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'JUnit 5', v_speaker_id, 1);
END IF;

-- April Meetup: 2016-04-18
SELECT id INTO v_event_id FROM event WHERE meetup_id = '229195719';
IF v_event_id IS NOT NULL THEN
    -- Likely Dominik Dorn or Play team
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'What''s new in Play Framework 2.5', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'Lagom - the microservice framework', v_speaker_id, 1);
END IF;

-- March Meetup: 2016-03-14
SELECT id INTO v_event_id FROM event WHERE meetup_id = '229020934';
IF v_event_id IS NOT NULL THEN
    -- Speakers unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Redis', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'Groovy Scripting', v_speaker_id, 1);
END IF;

-- 2015 Talks

-- December Meetup: 2015-12-14
SELECT id INTO v_event_id FROM event WHERE meetup_id = '226926429';
IF v_event_id IS NOT NULL THEN
    -- NetRexx speaker unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'NetRexx - human oriented language for the JVM', v_speaker_id, 0);

    -- Martin Večeřa and Pavel Macík
    v_speaker_id := get_or_create_speaker('Martin Večeřa', 'marvec', 'Performance testing expert and PerfCake creator.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'PerfCake - Performance testing', v_speaker_id, 1);
    -- Add co-speaker
    v_speaker_id := get_or_create_speaker('Pavel Macík', 'pmacik', 'Performance engineer and PerfCake contributor.');
    INSERT INTO talk_speaker (talk_id, speaker_id) VALUES (v_talk_id, v_speaker_id);
END IF;

-- October Meetup: 2015-10-12
SELECT id INTO v_event_id FROM event WHERE meetup_id = '225365483';
IF v_event_id IS NOT NULL THEN
    -- Speakers unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Se7en deadly deployment sins', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'Smart Cloud Load Balancing', v_speaker_id, 1);
END IF;

-- July Meetup: 2015-07-06
SELECT id INTO v_event_id FROM event WHERE meetup_id = '221724485';
IF v_event_id IS NOT NULL THEN
    -- Speaker unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'AWS Deployment Mechanics [Workshop]', v_speaker_id, 0);
END IF;

-- June Meetup: 2015-06-08
SELECT id INTO v_event_id FROM event WHERE meetup_id = '221724478';
IF v_event_id IS NOT NULL THEN
    -- Speakers unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Spring Boot', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'One VM to rule them all (GraalVM)', v_speaker_id, 1);
END IF;

-- May Meetup: 2015-05-11 (JSUG #70)
SELECT id INTO v_event_id FROM event WHERE meetup_id = '221724475';
IF v_event_id IS NOT NULL THEN
    -- Likely Dominik Dorn
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Playframework 2.4, Akka-Persistence', v_speaker_id, 0);
END IF;

-- April Meetup: 2015-04-20 (JSUG 69)
SELECT id INTO v_event_id FROM event WHERE meetup_id = '221390472';
IF v_event_id IS NOT NULL THEN
    -- Speaker unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Event Sourcing & CQRS', v_speaker_id, 0);
END IF;

-- March Meetup: 2015-03-30 (JSUG 68)
SELECT id INTO v_event_id FROM event WHERE meetup_id = '221237284';
IF v_event_id IS NOT NULL THEN
    -- Speakers unknown
    v_speaker_id := get_or_create_speaker('Unknown Speaker', NULL, 'Speaker at Java Vienna Meetup.');
    v_talk_id := create_talk_with_speaker(v_event_id, 'Apache Tapestry 5', v_speaker_id, 0);
    v_talk_id := create_talk_with_speaker(v_event_id, 'Java Server Monitoring', v_speaker_id, 1);
END IF;

-- Add more speakers that appear frequently
-- Sebastian Daschner
SELECT id INTO v_speaker_id FROM speaker WHERE name = 'Sebastian Daschner' LIMIT 1;
IF v_speaker_id IS NULL THEN
    v_speaker_id := get_or_create_speaker('Sebastian Daschner', 'sdaschner', 'Java Champion, Developer Advocate, and cloud-native expert.');
END IF;

-- Philipp Krenn
SELECT id INTO v_speaker_id FROM speaker WHERE name = 'Philipp Krenn' LIMIT 1;
IF v_speaker_id IS NULL THEN
    v_speaker_id := get_or_create_speaker('Philipp Krenn', 'xeraa', 'Developer advocate at Elastic, specializing in observability and security.');
END IF;

END $$;

-- Clean up temporary functions
DROP FUNCTION IF EXISTS get_or_create_speaker(VARCHAR, VARCHAR, TEXT);
DROP FUNCTION IF EXISTS create_talk_with_speaker(BIGINT, VARCHAR, BIGINT, INT);

-- Add some useful queries to verify the import
-- SELECT COUNT(*) as speaker_count FROM speaker;
-- SELECT COUNT(*) as talk_count FROM talk;
-- SELECT COUNT(*) as resource_count FROM talk_resource;
-- SELECT e.title, e.meetup_id, COUNT(t.id) as talk_count
-- FROM event e
-- LEFT JOIN talk t ON t.event_id = e.id
-- GROUP BY e.id, e.title, e.meetup_id
-- ORDER BY e.start_date_time DESC;