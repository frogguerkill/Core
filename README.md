# Core Plugin 2.0

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.4-green.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spigot](https://img.shields.io/badge/Spigot-API-yellow.svg)
![Version](https://img.shields.io/badge/version-2.0.0-blue.svg)

A comprehensive Minecraft server core plugin with essential features, improved architecture, and robust database management.

## 📋 Features

### Player Management
- **Database Integration**: MySQL with HikariCP connection pooling
- **Player Data**: Automatic player registration and data persistence
- **Chat Colors**: Customizable chat colors with GUI selector
- **Points System**: Track and manage player points

### Commands

#### Administrative
- `/fly [player]` - Toggle fly mode
- `/heal [player]` - Heal player (health & hunger)
- `/speed <1-10> [player]` - Change player speed
- `/gm <0|1|2|3> [player]` - Change gamemode
- `/clear [player]` - Clear inventory
- `/killmobs [radius]` - Remove all mobs in area
- `/cc` - Clear chat for all players
- `/sign <line> <text>` - Edit sign text
- `/enchant <enchantment> <level>` - Enchant items
- `/desencantar` - Remove enchantments from items
- `/fakes <add|remove|list>` - Manage fake players
- `/point <add|remove|set> <player> <amount>` - Manage points
- `/vanish [player]` - Toggle vanish mode

#### Teleportation
- `/spawn` - Teleport to spawn
- `/mina` - Teleport to mine
- `/terrenos` - Teleport to plots
- `/arena` - Teleport to arena

#### Player Features
- `/cores` - Open chat color selection GUI
- `/g <message>` - Send global chat message
- `/vip` - Open VIP menu

### Special Features
- **Jump Pads**: Pressure plates with boost functionality
- **Farmland Protection**: Prevent farmland trampling
- **Explosion Protection**: Disable entity explosions
- **Custom MOTD**: Dynamic server list messages
- **Maintenance Mode**: Built-in maintenance system
- **Cooldown System**: Flexible cooldown management
- **Permission Groups**: Organized permission system

## 🛠️ Installation

### Requirements
- Java 17 or higher
- Spigot/Paper 1.20.4 or higher
- MySQL 5.7+ or MariaDB 10.2+

### Steps

1. **Download** the latest release from [Releases](https://github.com/frogguerkill/Core/releases)

2. **Place** the JAR file in your server's `plugins` folder

3. **Configure** MySQL in `plugins/Core/config.yml`:
```yaml
mysql:
  host: 'localhost'
  port: 3306
  database: 'minecraft'
  user: 'root'
  password: 'your_password'
```

4. **Restart** your server

5. **Verify** the plugin loaded successfully in console

## ⚙️ Configuration

### Database Configuration
```yaml
mysql:
  host: 'localhost'
  port: 3306
  database: 'minecraft'
  user: 'root'
  password: 'password'
  pool:
    maximum-pool-size: 10
    minimum-idle: 2
    connection-timeout: 30000
    idle-timeout: 600000
    max-lifetime: 1800000
```

### Messages
All messages are customizable in `config.yml`:
```yaml
messages:
  prefix: '&8[&6Core&8]&r '
  no-permission: '&cYou do not have permission.'
  player-not-found: '&cPlayer not found or offline.'
  # ... more messages
```

### Teleport Locations
Configure teleport destinations:
```yaml
teleports:
  spawn:
    world: 'world'
    x: 0.5
    y: 100.0
    z: 0.5
    yaw: 0.0
    pitch: 0.0
    cooldown: 0
```

### Features
Enable/disable features:
```yaml
features:
  maintenance:
    enabled: false
  protection:
    disable-explosions: true
    protect-farmland: true
  propellants:
    enabled: true
    vertical-strength: 1.3
```

## 🔑 Permissions

### Master Permission
- `core.*` - Grants all permissions (default: op)

### Individual Permissions
| Permission | Description |
|-----------|-------------|
| `core.fly` | Use /fly command |
| `core.fly.other` | Toggle fly for other players |
| `core.heal` | Use /heal command |
| `core.heal.other` | Heal other players |
| `core.speed` | Use /speed command |
| `core.speed.other` | Change speed for other players |
| `core.gamemode` | Use /gm command |
| `core.gamemode.other` | Change gamemode for other players |
| `core.clear` | Use /clear command |
| `core.clear.other` | Clear inventory of other players |
| `core.clearchat` | Use /cc command |
| `core.enchant` | Use /enchant command |
| `core.disenchant` | Use /desencantar command |
| `core.killmobs` | Use /killmobs command |
| `core.sign` | Use /sign command |
| `core.point` | Manage points |
| `core.fakes` | Manage fake players |
| `core.vanish` | Use vanish command |
| `core.vanish.see` | See vanished players |

## 🏗️ Building from Source

### Requirements
- Java Development Kit (JDK) 17+
- Maven 3.8+
- Git

### Build Steps
```bash
# Clone the repository
git clone https://github.com/frogguerkill/Core.git
cd Core

# Build with Maven
mvn clean package

# The compiled JAR will be in target/Core-2.0.0-SNAPSHOT.jar
```

### Development Setup
```bash
# Install dependencies
mvn clean install

# Run tests
mvn test

# Generate JavaDocs
mvn javadoc:javadoc
```

## 📊 Architecture

### Project Structure
```
Core/
├── src/
│   ├── core/
│   │   ├── Main.java              # Plugin main class
│   │   ├── commands/              # Command implementations
│   │   │   ├── BaseCommand.java   # Base command class
│   │   │   ├── CommandFly.java
│   │   │   └── CommandHeal.java
│   │   ├── api/                   # Utility APIs
│   │   │   ├── Cooldowns.java
│   │   │   ├── Teleports.java
│   │   │   └── ...
│   │   ├── database/              # Database management
│   │   │   ├── MySQL.java         # Connection pool manager
│   │   │   └── PlayerTable.java   # Player data access
│   │   ├── listeners/             # Event listeners
│   │   │   ├── GlobalListeners.java
│   │   │   └── ChatListener.java
│   │   └── util/                  # Utilities
│   │       └── MessageManager.java
│   └── main/
│       └── resources/
│           ├── plugin.yml
│           └── config.yml
├── pom.xml                        # Maven configuration
└── README.md
```

### Key Improvements in v2.0

1. **Connection Pooling**: HikariCP for efficient database connections
2. **Message System**: Centralized, configurable message management
3. **Base Command**: Reduced code duplication with inheritance
4. **Better Error Handling**: Comprehensive logging and user feedback
5. **Resource Management**: Proper try-with-resources usage
6. **JavaDoc**: Complete documentation for all public APIs
7. **Maven Build**: Standardized build system
8. **Configuration**: Extensive configuration options
9. **Performance**: Optimized database queries and caching
10. **Maintainability**: Clean, organized, and well-documented code

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/AmazingFeature`)
3. **Commit** your changes (`git commit -m 'Add some AmazingFeature'`)
4. **Push** to the branch (`git push origin feature/AmazingFeature`)
5. **Open** a Pull Request

### Code Style
- Use meaningful variable and method names
- Add JavaDoc comments for public methods
- Follow Java naming conventions
- Keep methods focused and concise
- Write clean, readable code

## 🐛 Bug Reports

Found a bug? Please open an issue with:
- **Description**: What happened?
- **Steps to Reproduce**: How to trigger the bug?
- **Expected Behavior**: What should happen?
- **Environment**: Server version, plugin version, etc.
- **Logs**: Relevant error messages

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/frogguerkill/Core/issues)
- **Discussions**: [GitHub Discussions](https://github.com/frogguerkill/Core/discussions)

## 🙏 Acknowledgments

- **Spigot Team** - For the Spigot API
- **HikariCP** - For the excellent connection pool library
- **Community** - For feedback and contributions

## 📈 Changelog

### Version 2.0.0 (2024)
- ✨ Complete code refactoring
- ✨ Added HikariCP connection pooling
- ✨ Implemented centralized message system
- ✨ Created base command class for consistency
- ✨ Improved error handling and logging
- ✨ Added comprehensive JavaDoc documentation
- ✨ Migrated to Maven build system
- ✨ Enhanced configuration options
- ✨ Optimized database queries
- ✨ Added proper resource management
- 🐛 Fixed various bugs from v1.x
- 📝 Complete README documentation

### Version 1.0.0
- Initial release
- Basic commands and features
- MySQL integration
- Player management system

---

**Made with ❤️ for the Minecraft community**
