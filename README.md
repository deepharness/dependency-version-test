# Java Maven Project with Conflicting Dependencies

## Project Structure
```
dependency-version-test/
├── pom.xml
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── example/
│   │               └── HelloWorldApplication.java
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── HelloWorldApplicationTest.java
├── .dependabot/
│   └── config.yml
└── README.md
```

## Key Features for Dependabot Testing

### 1. **Dependency Conflicts**
- **Jackson**: Multiple modules (core, databind, yaml) that must stay in sync
- **Spring Boot**: Brings its own Jackson dependencies that may conflict
- **Logging**: SLF4J with Logback, commonly updated by Dependabot
- **HTTP Clients**: Both Apache HttpClient and OkHttp with shared dependencies

### 2. **Version Management**
- Properties-based version management for easier updates
- Profile for testing with latest versions
- Mix of direct and transitive dependencies

### 3. **Dependabot Configuration**
Create `.dependabot/config.yml`:
```yaml
version: 2
updates:
  - package-ecosystem: "maven"
    directory: "/"
    schedule:
      interval: "weekly"
    open-pull-requests-limit: 10
    reviewers:
      - "your-github-username"
    assignees:
      - "your-github-username"
```

## Setup Instructions

### 1. **Create Project Directory**
```bash
mkdir dependency-version-test
cd dependency-version-test
```

### 2. **Create Maven Structure**
```bash
mkdir -p src/main/java/com/example
mkdir -p src/test/java/com/example
mkdir -p .dependabot
```

### 3. **Add Files**
- Copy `pom.xml` to project root
- Copy `HelloWorldApplication.java` to `src/main/java/com/example/`
- Create test file and Dependabot config

### 4. **Build and Run**
```bash
# Clean and compile
mvn clean compile

# Run dependency analysis
mvn dependency:tree
mvn dependency:analyze

# Check for conflicts
mvn dependency:analyze-duplicate

# Run the application
mvn spring-boot:run

# Test endpoints
curl http://localhost:8080/
curl http://localhost:8080/versions
curl http://localhost:8080/dependency-info
```

### 5. **Test with Different Profiles**
```bash
# Run with latest versions
mvn clean compile -Platest-versions
mvn spring-boot:run -Platest-versions
```

## Dependabot Testing Scenarios

### **Scenario 1: Jackson Version Conflicts**
- Dependabot will try to update Jackson modules independently
- May cause version mismatches between jackson-core and jackson-databind
- Test: Check if application still serializes/deserializes correctly

### **Scenario 2: Spring Boot Major Version Upgrade**
- Spring Boot 2.x → 3.x brings Java 17+ requirement
- Changes in Jackson, Tomcat, and other dependencies
- Test: Verify application starts and endpoints work

### **Scenario 3: Transitive Dependency Updates**
- Updates to libraries that share common dependencies
- Example: Both Spring and Jackson use same annotation libraries
- Test: Check dependency resolution and runtime compatibility

### **Scenario 4: Security Updates**
- Dependabot prioritizes security updates
- May force incompatible version combinations
- Test: Verify security fixes don't break functionality

## Useful Maven Commands

```bash
# Show effective POM (after property resolution)
mvn help:effective-pom

# Show dependency tree with conflicts
mvn dependency:tree -Dverbose

# Analyze dependencies for issues
mvn dependency:analyze-only

# Check for newer versions
mvn versions:display-dependency-updates

# Update to latest versions (for manual testing)
mvn versions:use-latest-versions
```

## Monitoring Dependency Updates

The application provides several endpoints to verify dependency versions after updates:

- `/versions` - Shows library functionality working
- `/dependency-info` - Shows loaded package versions
- `/health` - Basic health check

This setup will give Dependabot plenty of opportunities to create version conflicts and test dependency resolution strategies.