# Temenos Library Dependencies

This directory is for reference documentation about Temenos T24 library dependencies.

## Required Libraries

The following Temenos libraries are required for building L3 projects:

### Core T24 API Libraries
- `t24-api.jar` (from TAFJ distribution)
- `tafj-api.jar` (from TAFJ distribution)

### Custom Table Libraries
- `CSD_TmbBulkPaymentTables.jar`
- `CSD_TmbInterfaceTables.jar`

## Installation Options

### Option 1: Local Maven Repository (Development)

```bash
# Install T24 API
mvn install:install-file \
  -Dfile=/path/to/tafj/lib/t24-api.jar \
  -DgroupId=com.temenos.t24 \
  -DartifactId=t24-api \
  -Dversion=R24 \
  -Dpackaging=jar

mvn install:install-file \
  -Dfile=/path/to/tafj/lib/tafj-api.jar \
  -DgroupId=com.temenos.t24 \
  -DartifactId=tafj-api \
  -Dversion=R24 \
  -Dpackaging=jar

# Install Custom Tables
mvn install:install-file \
  -Dfile=/path/to/CSD_TmbBulkPaymentTables.jar \
  -DgroupId=com.temenos.t24.custom \
  -DartifactId=CSD_TmbBulkPaymentTables \
  -Dversion=1.0.0 \
  -Dpackaging=jar
```

### Option 2: Corporate Maven Repository (Recommended for Teams)

1. Upload JARs to your Nexus/Artifactory
2. Configure `settings.xml`:

```xml
<settings>
  <servers>
    <server>
      <id>corporate-nexus</id>
      <username>your-username</username>
      <password>your-password</password>
    </server>
  </servers>
  
  <profiles>
    <profile>
      <id>corporate</id>
      <repositories>
        <repository>
          <id>corporate-nexus</id>
          <url>http://nexus.yourcompany.com/repository/maven-releases</url>
        </repository>
      </repositories>
    </profile>
  </profiles>
  
  <activeProfiles>
    <activeProfile>corporate</activeProfile>
  </activeProfiles>
</settings>
```

3. Uncomment dependency declarations in project POM files

## Library Locations

Typical Temenos installation paths:
- **TAFJ Libraries**: `$T24_HOME/tafj/lib/`
- **T24 Libraries**: `$T24_HOME/bnk/t24lib/`
- **Custom Libraries**: `$T24_HOME/bnk/local/`

## Notes

- All Temenos libraries should use `<scope>provided</scope>` in POM
- They are provided by the T24 runtime environment
- Not needed in final JAR deployment
