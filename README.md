# Temenos CSD L3 Projects

This repository contains Temenos T24 L3 (Level 3) Java extensibility projects with integrated CI/CD pipelines.

## Projects

- **csd-tmb-bulkpay**: Bulk payment file processing service using T24 ServiceLifecycle hooks

## Getting Started

### Prerequisites

- Java 8 or higher
- Maven 3.6+
- Temenos T24 R24 installation (for deployment)
- Access to Temenos API libraries

### Building

```bash
# Build all projects
mvn clean install

# Build specific project
cd l3-projects/csd-tmb-bulkpay
mvn clean package
```

### Running Tests

```bash
# Run all tests
mvn test

# Generate coverage report
mvn jacoco:report
```

## Project Structure

```
.
├── l3-projects/           # L3 extensibility projects
│   └── csd-tmb-bulkpay/  # Bulk payment processing
├── docs/                  # Documentation
├── lib/                   # Library references
└── .github/workflows/     # CI/CD pipelines
```

## Documentation

- [Development Guide](docs/development-guide.md)
- [Deployment Guide](docs/deployment-guide.md)

## CI/CD

This repository uses GitHub Actions for:
- **Maven Build**: Automated builds on Java 8 & 11
- **CodeQL**: Security scanning
- **SonarQube**: Code quality analysis

## License

See [LICENSE](LICENSE) and [LICENSE-CODE](LICENSE-CODE)

## Contributing

1. Create feature branch from `develop`
2. Make changes with tests
3. Submit pull request
4. Ensure CI/CD passes
