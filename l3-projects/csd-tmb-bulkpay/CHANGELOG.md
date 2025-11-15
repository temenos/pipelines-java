# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2025-11-15

### Added
- Initial Maven project structure
- ServiceLifecycle hook implementation for bulk payment processing
- Multi-entry and single-entry file parsing
- Funds validation for SINGLE CREDIT transactions
- Physical marker file creation in load directory
- Company ID extraction from file header
- Comprehensive unit test framework
- CI/CD pipeline with GitHub Actions
- SonarQube integration for code quality

### Fixed
- DRIFT-FIX-01: Restored funds validation logic
- DRIFT-FIX-02: Restored marker file creation functionality
- DRIFT-FIX-03: Restored company ID extraction from file

## [Unreleased]

### Planned
- Additional parser implementations
- Enhanced error handling and reporting
- Performance optimizations
