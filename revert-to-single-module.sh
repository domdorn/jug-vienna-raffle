#!/bin/bash

# Script to revert to single module structure while keeping code organizationally separated

set -e  # Exit on error

echo "Reverting to single module structure..."

# Step 1: Move all Java source code back
echo "Step 1: Moving Java source code back to src/main/java..."
mkdir -p src/main/java/com/dominikdorn/javavienna/portal

# Move model sources
echo "  - Moving model sources..."
if [ -d "model/src/main/java/com/dominikdorn/javavienna/portal/domain" ]; then
    cp -r model/src/main/java/com/dominikdorn/javavienna/portal/domain src/main/java/com/dominikdorn/javavienna/portal/
fi

# Move application sources  
echo "  - Moving application sources..."
if [ -d "application/src/main/java/com/dominikdorn/javavienna/portal" ]; then
    cp -r application/src/main/java/com/dominikdorn/javavienna/portal/* src/main/java/com/dominikdorn/javavienna/portal/
fi

# Move adapter sources
echo "  - Moving adapter sources..."
if [ -d "adapter/src/main/java/com/dominikdorn/javavienna/portal" ]; then
    cp -r adapter/src/main/java/com/dominikdorn/javavienna/portal/* src/main/java/com/dominikdorn/javavienna/portal/
fi

# Move bootstrap sources
echo "  - Moving bootstrap sources..."
if [ -d "bootstrap/src/main/java/com/dominikdorn/javavienna/portal" ]; then
    cp -r bootstrap/src/main/java/com/dominikdorn/javavienna/portal/* src/main/java/com/dominikdorn/javavienna/portal/
fi

# Step 2: Move test sources back
echo "Step 2: Moving test sources back to src/test/java..."
mkdir -p src/test/java/com/dominikdorn/javavienna/portal

# Move all test sources
for module in model application adapter bootstrap; do
    if [ -d "$module/src/test/java/com/dominikdorn/javavienna/portal" ]; then
        echo "  - Moving $module test sources..."
        cp -r $module/src/test/java/com/dominikdorn/javavienna/portal/* src/test/java/com/dominikdorn/javavienna/portal/ 2>/dev/null || true
    fi
done

# Step 3: Move resources
echo "Step 3: Moving resources..."
mkdir -p src/main/resources

# Move main resources
for module in bootstrap adapter application; do
    if [ -d "$module/src/main/resources" ]; then
        echo "  - Moving $module resources..."
        cp -r $module/src/main/resources/* src/main/resources/ 2>/dev/null || true
    fi
done

# Step 4: Move test resources  
echo "Step 4: Moving test resources..."
mkdir -p src/test/resources

# Move test resources that were previously moved
if [ -d "adapter/src/test/resources" ]; then
    echo "  - Moving adapter test resources..."
    cp -r adapter/src/test/resources/* src/test/resources/ 2>/dev/null || true
fi

if [ -d "bootstrap/src/test/resources" ]; then
    echo "  - Moving bootstrap test resources..."
    cp -r bootstrap/src/test/resources/* src/test/resources/ 2>/dev/null || true
fi

# Step 5: Frontend is already in the right place (src/main/frontend)
echo "Step 5: Frontend resources are already in src/main/frontend"

# Step 6: Create backup of current pom.xml
echo "Step 6: Creating backup of current pom.xml..."
cp pom.xml pom.xml.multi-module-backup

# Step 7: Restore single module pom.xml structure
echo "Step 7: Creating single module pom.xml..."
cat > pom.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.4</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    
    <groupId>com.dominikdorn.javavienna.portal</groupId>
    <artifactId>jug-vienna-raffle</artifactId>
    <version>1.0-SNAPSHOT</version>
    <name>JUG Vienna Raffle</name>
    
    <properties>
        <java.version>17</java.version>
        <vaadin.version>24.7.2</vaadin.version>
        <selenium.version>4.26.0</selenium.version>
        <node.version>v18.20.2</node.version>
    </properties>
    
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.vaadin</groupId>
                <artifactId>vaadin-bom</artifactId>
                <version>${vaadin.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <dependencies>
        <!-- Spring Boot starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <!-- Vaadin -->
        <dependency>
            <groupId>com.vaadin</groupId>
            <artifactId>vaadin-spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.parttio</groupId>
            <artifactId>line-awesome</artifactId>
            <version>2.0.0</version>
        </dependency>
        <dependency>
            <groupId>com.vaadin.componentfactory</groupId>
            <artifactId>cookie-consent</artifactId>
            <version>24.1.0</version>
        </dependency>
        <dependency>
            <groupId>org.vaadin.klaudeta</groupId>
            <artifactId>grid-pagination</artifactId>
            <version>5.0.0</version>
        </dependency>
        <dependency>
            <groupId>com.vaadin</groupId>
            <artifactId>vaadin-confirm-dialog-flow</artifactId>
        </dependency>
        <dependency>
            <groupId>com.vaadin</groupId>
            <artifactId>vaadin-map-flow</artifactId>
        </dependency>
        <dependency>
            <groupId>com.flowingcode.vaadin.addons</groupId>
            <artifactId>error-window-vaadin</artifactId>
            <version>4.1.0</version>
        </dependency>
        <dependency>
            <groupId>in.virit</groupId>
            <artifactId>viritin</artifactId>
            <version>2.9.12</version>
        </dependency>
        
        <!-- Database -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
        </dependency>
        
        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Retrofit for HTTP clients -->
        <dependency>
            <groupId>com.squareup.retrofit2</groupId>
            <artifactId>retrofit</artifactId>
            <version>2.9.0</version>
        </dependency>
        <dependency>
            <groupId>com.squareup.retrofit2</groupId>
            <artifactId>converter-jackson</artifactId>
            <version>2.9.0</version>
        </dependency>
        
        <!-- Test dependencies -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-testcontainers</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>postgresql</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.vaadin</groupId>
            <artifactId>vaadin-testbench-junit5</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <defaultGoal>spring-boot:run</defaultGoal>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <jvmArguments>-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5251</jvmArguments>
                    <wait>500</wait>
                    <maxAttempts>240</maxAttempts>
                </configuration>
            </plugin>
            
            <plugin>
                <groupId>com.vaadin</groupId>
                <artifactId>vaadin-maven-plugin</artifactId>
                <version>${vaadin.version}</version>
                <executions>
                    <execution>
                        <goals>
                            <goal>prepare-frontend</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
    
    <profiles>
        <profile>
            <id>production</id>
            <dependencies>
                <dependency>
                    <groupId>com.vaadin</groupId>
                    <artifactId>vaadin-core</artifactId>
                    <exclusions>
                        <exclusion>
                            <groupId>com.vaadin</groupId>
                            <artifactId>vaadin-dev</artifactId>
                        </exclusion>
                    </exclusions>
                </dependency>
            </dependencies>
            <build>
                <plugins>
                    <plugin>
                        <groupId>com.vaadin</groupId>
                        <artifactId>vaadin-maven-plugin</artifactId>
                        <version>${vaadin.version}</version>
                        <executions>
                            <execution>
                                <goals>
                                    <goal>build-frontend</goal>
                                </goals>
                            </execution>
                        </executions>
                    </plugin>
                </plugins>
            </build>
        </profile>
        
        <profile>
            <id>it</id>
            <build>
                <plugins>
                    <plugin>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-maven-plugin</artifactId>
                        <executions>
                            <execution>
                                <id>start-spring-boot</id>
                                <phase>pre-integration-test</phase>
                                <goals>
                                    <goal>start</goal>
                                </goals>
                            </execution>
                            <execution>
                                <id>stop-spring-boot</id>
                                <phase>post-integration-test</phase>
                                <goals>
                                    <goal>stop</goal>
                                </goals>
                            </execution>
                        </executions>
                    </plugin>
                    
                    <plugin>
                        <groupId>org.apache.maven.plugins</groupId>
                        <artifactId>maven-failsafe-plugin</artifactId>
                        <executions>
                            <execution>
                                <goals>
                                    <goal>integration-test</goal>
                                    <goal>verify</goal>
                                </goals>
                            </execution>
                        </executions>
                        <configuration>
                            <trimStackTrace>false</trimStackTrace>
                            <enableAssertions>true</enableAssertions>
                        </configuration>
                    </plugin>
                </plugins>
            </build>
        </profile>
    </profiles>
    
    <repositories>
        <repository>
            <id>Vaadin Directory</id>
            <url>https://maven.vaadin.com/vaadin-addons</url>
            <snapshots>
                <enabled>false</enabled>
            </snapshots>
        </repository>
    </repositories>
</project>
EOF

# Step 8: Update the run script
echo "Step 8: Updating 05_run_mvn.sh..."
cat > 05_run_mvn.sh << 'EOF'
#!/usr/bin/env bash

# Ensure we're using the latest source code
echo "Cleaning and compiling the project to ensure latest code..."
if mvn clean compile; then
    echo "Compilation successful. Starting application..."
    mvn spring-boot:run
else
    echo "Compilation failed. Please fix the errors before running."
    exit 1
fi
EOF
chmod +x 05_run_mvn.sh

echo ""
echo "================================================================"
echo "Revert to single module complete!"
echo "================================================================"
echo ""
echo "Next steps:"
echo ""
echo "1. Verify the structure:"
echo "   - Check src/main/java for all Java sources"
echo "   - Check src/main/frontend for frontend resources"
echo "   - Check src/test for test sources"
echo ""
echo "2. Test the build:"
echo "   mvn clean compile"
echo ""
echo "3. If everything works, remove the module directories:"
echo "   rm -rf model/ application/ adapter/ bootstrap/"
echo ""
echo "4. Run the application:"
echo "   ./05_run_mvn.sh"
echo ""
echo "Your multi-module pom.xml has been backed up as pom.xml.multi-module-backup"
echo "================================================================"