# Contributing to Core Plugin

First off, thank you for considering contributing to Core Plugin! It's people like you that make this plugin better for everyone.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [How Can I Contribute?](#how-can-i-contribute)
- [Development Setup](#development-setup)
- [Coding Standards](#coding-standards)
- [Pull Request Process](#pull-request-process)
- [Reporting Bugs](#reporting-bugs)
- [Suggesting Features](#suggesting-features)

## 📜 Code of Conduct

This project and everyone participating in it is governed by our Code of Conduct. By participating, you are expected to uphold this code.

### Our Standards

- **Be Respectful**: Treat everyone with respect and kindness
- **Be Constructive**: Provide constructive feedback
- **Be Collaborative**: Work together towards common goals
- **Be Patient**: Remember that we're all learning
- **Be Professional**: Maintain professionalism in all interactions

## 🤝 How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check existing issues to avoid duplicates.

**Good Bug Report:**
```markdown
**Description**
Clear description of the bug

**Steps to Reproduce**
1. Go to '...'
2. Click on '....'
3. See error

**Expected Behavior**
What should happen

**Actual Behavior**
What actually happens

**Environment**
- Server: Spigot 1.20.4
- Plugin Version: 2.0.0
- Java Version: 17

**Logs**
```
[ERROR] Stack trace here...
```
```

### Suggesting Features

Feature suggestions are tracked as GitHub issues.

**Good Feature Request:**
```markdown
**Is your feature request related to a problem?**
Clear description of the problem

**Describe the solution you'd like**
Clear description of what you want to happen

**Describe alternatives you've considered**
Alternative solutions you've thought about

**Additional context**
Any other context, screenshots, examples
```

### Code Contributions

1. **Fork** the repository
2. **Create** a branch (`git checkout -b feature/AmazingFeature`)
3. **Make** your changes
4. **Test** your changes thoroughly
5. **Commit** your changes (`git commit -m 'Add some AmazingFeature'`)
6. **Push** to the branch (`git push origin feature/AmazingFeature`)
7. **Open** a Pull Request

## 🛠️ Development Setup

### Prerequisites

- Java Development Kit (JDK) 17 or higher
- Maven 3.8 or higher
- Git
- An IDE (IntelliJ IDEA recommended)

### Setup Steps

```bash
# 1. Fork and clone the repository
git clone https://github.com/YOUR_USERNAME/Core.git
cd Core

# 2. Build the project
mvn clean install

# 3. Import into your IDE
# For IntelliJ IDEA: File > Open > Select pom.xml

# 4. Set up test server (optional)
mkdir test-server
# Download Spigot and place in test-server/
# Copy built plugin to test-server/plugins/
```

### Building

```bash
# Clean build
mvn clean package

# Build without tests
mvn clean package -DskipTests

# Run tests
mvn test

# Generate JavaDocs
mvn javadoc:javadoc
```

## 📝 Coding Standards

### Java Style Guide

#### Naming Conventions

```java
// Classes: PascalCase
public class PlayerManager { }

// Methods: camelCase
public void updatePlayer() { }

// Variables: camelCase
private String playerName;

// Constants: UPPER_SNAKE_CASE
public static final int MAX_PLAYERS = 100;

// Packages: lowercase
package core.database;
```

#### Code Structure

```java
/**
 * JavaDoc comment for class
 * Explain what this class does
 */
public class ExampleClass {

    // Constants first
    private static final String PREFIX = "Core";
    
    // Instance variables
    private final String name;
    private int count;
    
    /**
     * Constructor with JavaDoc
     * @param name The name parameter
     */
    public ExampleClass(String name) {
        this.name = name;
        this.count = 0;
    }
    
    /**
     * Public methods with JavaDoc
     * @return Description of return value
     */
    public String getName() {
        return name;
    }
    
    /**
     * Method with multiple parameters
     * @param value The value to add
     * @param notify Whether to notify
     * @return true if successful
     */
    public boolean addValue(int value, boolean notify) {
        // Implementation
        return true;
    }
    
    // Private methods at the end
    private void internalMethod() {
        // Implementation
    }
}
```

#### Best Practices

**DO:**
```java
// Use try-with-resources
try (Connection conn = mysql.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    // Use resources
}

// Use meaningful variable names
String playerName = player.getName();
int totalPoints = calculatePoints();

// Add JavaDoc to public methods
/**
 * Gets the player's balance
 * @param uuid Player's unique ID
 * @return Player balance or 0 if not found
 */
public double getBalance(UUID uuid) {
    // Implementation
}

// Use proper error handling
try {
    // Risky operation
} catch (SQLException e) {
    logger.warning("Failed to update player: " + e.getMessage());
    return false;
}
```

**DON'T:**
```java
// Don't ignore exceptions
try {
    // Code
} catch (Exception e) {
    // Empty catch block - BAD!
}

// Don't use magic numbers
if (player.getLevel() > 50) { } // What is 50?
// Instead:
private static final int MAX_LEVEL = 50;
if (player.getLevel() > MAX_LEVEL) { }

// Don't leave resources open
Connection conn = getConnection(); // Might leak!
// Instead use try-with-resources

// Don't use abbreviated names
String pn = p.getName(); // What is pn? What is p?
// Instead:
String playerName = player.getName();
```

### Command Implementation

When creating new commands, extend `BaseCommand`:

```java
package core.commands;

import core.Main;
import org.bukkit.entity.Player;

public class CommandExample extends BaseCommand {

    public CommandExample(Main plugin) {
        super(plugin);
    }

    @Override
    protected void execute(Player player, String[] args) {
        // Your command logic here
        
        // Use message manager
        messages.send(player, "example.message");
        
        // Get player argument
        Player target = getPlayerArgument(player, args, 0);
        if (target == null) return;
        
        // Get integer argument
        Integer amount = getIntArgument(player, args, 1, 1, 100);
        if (amount == null) return;
    }

    @Override
    protected String getPermission() {
        return "core.example";
    }
}
```

### Database Operations

Follow this pattern for database operations:

```java
public boolean updatePlayer(UUID uuid, String data) {
    String sql = "UPDATE players SET data = ? WHERE uuid = ?";
    
    try (Connection conn = mysql.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setString(1, data);
        ps.setString(2, uuid.toString());
        
        int affected = ps.executeUpdate();
        return affected > 0;
        
    } catch (SQLException e) {
        logger.warning("Error updating player: " + e.getMessage());
        return false;
    }
}
```

## 🔄 Pull Request Process

### Before Submitting

- [ ] Code follows style guidelines
- [ ] JavaDoc added to public methods
- [ ] Code compiles without errors
- [ ] Tested on test server
- [ ] No unnecessary files included
- [ ] Git history is clean

### PR Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
How has this been tested?

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Commented hard-to-understand areas
- [ ] Documentation updated
- [ ] No new warnings
- [ ] Tests added/updated
- [ ] All tests pass
```

### Review Process

1. **Automated Checks**: CI will run tests automatically
2. **Code Review**: Maintainers will review your code
3. **Feedback**: Address any requested changes
4. **Approval**: Once approved, PR will be merged
5. **Release**: Changes will be included in next release

## 🧪 Testing

### Manual Testing

1. Build the plugin: `mvn clean package`
2. Copy JAR to test server plugins folder
3. Start test server
4. Test your changes thoroughly
5. Check console for errors
6. Test edge cases

### Writing Tests

```java
@Test
public void testPlayerExists() {
    // Arrange
    UUID testUuid = UUID.randomUUID();
    
    // Act
    boolean exists = playerTable.exists(testUuid);
    
    // Assert
    assertFalse(exists, "New UUID should not exist");
}
```

## 📚 Resources

- [Spigot API Documentation](https://hub.spigotmc.org/javadocs/spigot/)
- [Maven Documentation](https://maven.apache.org/guides/)
- [Java Documentation](https://docs.oracle.com/en/java/)
- [Git Documentation](https://git-scm.com/doc)

## ❓ Questions?

- **General Questions**: [GitHub Discussions](https://github.com/frogguerkill/Core/discussions)
- **Bug Reports**: [GitHub Issues](https://github.com/frogguerkill/Core/issues)
- **Security Issues**: Email maintainers directly

## 🎉 Recognition

Contributors will be:
- Listed in README.md
- Mentioned in release notes
- Part of the Core Plugin community

---

Thank you for contributing to Core Plugin! 🚀
