# mimetypes

Lightweight, dependency-free Java library to get the MIME type of a file from its extension.

## Requirements

Java 8 or later.

## Installation

The library is not on Maven Central yet, so build and install it locally
(building requires JDK 9 or later and Maven):

```bash
git clone https://github.com/matteobax/mimetypes.git
cd mimetypes
mvn install
```

Then add the dependency:

```xml
<dependency>
  <groupId>io.github.matteobax</groupId>
  <artifactId>mimetypes</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Usage

```java
import io.github.matteobax.mimetypes.MimeTypes;

MimeTypes.of("report.pdf");              // application/pdf
MimeTypes.of("REPORT.PDF");              // application/pdf
MimeTypes.of("unknown");                 // application/octet-stream
MimeTypes.of("unknown", "text/plain");   // text/plain
```

The type is determined by the file name only; the file content is not inspected.

## Credits

MIME type mappings are based on the `mime.types` file from Apache HTTP Server,
which its header declares to be in the public domain.
Additional mappings are in `custom.types`.

## License

[Apache License 2.0](LICENSE)