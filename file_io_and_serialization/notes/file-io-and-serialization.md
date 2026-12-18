# Java File I/O and Serialization

These notes introduce ways to read and write files in Java, work with files and
directories, and save or restore Java objects. The examples use modern Java
features where helpful and point out when a feature requires Java 11 or later.

## 1. The basic idea: bytes and characters

A file is stored as bytes. The bytes might represent text, or they might
represent something else, such as an image, audio, or a compressed file.

- A **byte stream** reads or writes raw bytes. Use one for binary data or when
  you need exact control over the bytes.
- A **character stream** reads or writes text as characters. It converts
  between bytes and characters using a character encoding such as UTF-8.

| What you are working with | Use |
| --- | --- |
| Text such as `.txt`, `.csv`, or source code | Character streams |
| Images, audio, PDFs, or other binary formats | Byte streams |
| A Java object stored in Java's serialization format | Object streams (built on byte streams) |

Do not use a character reader to copy a binary file. Decoding arbitrary bytes
as text can change or corrupt the data. Likewise, do not use a character writer
when the exact bytes matter.

### Common stream families

- `InputStream` and `OutputStream` are the base classes for byte input and
  output.
- `Reader` and `Writer` are the base classes for character input and output.
- `FileInputStream` and `FileOutputStream` work with file bytes.
- `FileReader` and `FileWriter` work with file characters, but use the platform
  default encoding. That default historically varied; Java 18 and later use
  UTF-8 by default unless configured otherwise. Prefer APIs where you can
  explicitly choose UTF-8.
- `BufferedReader` and `BufferedWriter` add buffering to character I/O.
- `ObjectInputStream` and `ObjectOutputStream` read and write serialized Java
  objects.

## 2. Read text with a buffered reader

Buffering reduces the number of low-level read operations. `BufferedReader`
also provides `readLine()`, which is convenient for line-oriented text.

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReadLines {
    public static void main(String[] args) throws IOException {
        Path path = Path.of("data", "message.txt");

        try (BufferedReader reader =
                     Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }
}
```

`readLine()` returns `null` at the end of the file. It does not include the
line-ending characters in the returned string.

The `try`-with-resources block closes the reader automatically, including when
an exception occurs. Streams and readers should normally be closed this way.
The method declares `throws IOException` to make the caller handle file errors
instead of silently ignoring them.

## 3. Write text with a buffered writer

```java
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class WriteLines {
    public static void main(String[] args) throws IOException {
        Path path = Path.of("data", "message.txt");

        try (BufferedWriter writer =
                     Files.newBufferedWriter(
                             path,
                             StandardCharsets.UTF_8,
                             StandardOpenOption.CREATE,
                             StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("Hello, file!");
            writer.newLine();
            writer.write("This is another line.");
        }
    }
}
```

The options here mean:

- `CREATE`: make the file if it does not exist.
- `TRUNCATE_EXISTING`: replace the existing file contents.

To add text to the end of an existing file instead, use `APPEND` and `CREATE`:

```java
try (BufferedWriter writer =
             Files.newBufferedWriter(
                     path,
                     StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE,
                     StandardOpenOption.APPEND)) {
    writer.write("Added at the end.");
    writer.newLine();
}
```

Be careful: `TRUNCATE_EXISTING` erases the old contents as soon as the file is
opened for writing.

## 4. The NIO.2 `Files` API

NIO.2 is the file API introduced in Java 7. It is in `java.nio.file` and works
with `Path` objects. `Files` provides convenient methods for common tasks.

### Read or write a whole text file

Java 11 and later provide `readString` and `writeString`:

```java
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

Path path = Path.of("notes.txt");

String contents = Files.readString(path, StandardCharsets.UTF_8);
System.out.println(contents);

Files.writeString(path, "New contents\n", StandardCharsets.UTF_8);
```

`writeString` creates the file if needed and replaces existing contents by
default. These whole-file methods are convenient for small files. For large
files, prefer buffered or streaming I/O so the entire file does not need to be
held in memory at once.

For Java 8, use `Files.readAllLines(path, StandardCharsets.UTF_8)` for a small
file, or use `Files.newBufferedReader` and `Files.newBufferedWriter` as in the
previous examples. Avoid assuming that the machine's default encoding is UTF-8.

### Read all lines

```java
List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
for (String line : lines) {
    System.out.println(line);
}
```

Add `import java.util.List;` when using this example. `readAllLines` stores all
the lines in memory, so it is best for files of a manageable size.

## 5. Work with paths, files, and directories

A `Path` describes a location. Prefer building paths from parts rather than
joining strings with `/` or `\`; Java uses the correct separator for the
operating system.

```java
Path folder = Path.of("data", "reports");
Path file = folder.resolve("summary.txt");
```

`Path.of` is available in Java 11 and later. In Java 8, use
`Paths.get("data", "reports")` instead and add `import java.nio.file.Paths;`.

Paths can be relative (interpreted from the program's current working
directory) or absolute. The working directory is not necessarily the folder
containing the Java source file.

### Check a path

```java
if (Files.exists(file)) {
    System.out.println("The path exists.");
}

if (Files.isRegularFile(file)) {
    System.out.println("It is a regular file.");
}

if (Files.isDirectory(folder)) {
    System.out.println("It is a directory.");
}
```

These checks are useful for user-friendly behavior, but the file can change
between checking and using it. Handle `IOException` from the actual operation
as well.

### Create directories

```java
Files.createDirectories(folder);
```

`createDirectories` creates any missing parent directories and does nothing if
the directory already exists. `Files.createDirectory(folder)` creates only the
final directory and fails if it already exists or a parent is missing.

### Copy, move, and delete

```java
Path copy = folder.resolve("summary-copy.txt");
Files.copy(file, copy);

Path moved = folder.resolve("archive.txt");
Files.move(copy, moved);

Files.delete(moved);
```

`copy` and `move` fail if the destination already exists. To replace it, pass
`StandardCopyOption.REPLACE_EXISTING`:

```java
Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
```

Add `import java.nio.file.StandardCopyOption;` when using that option.
`Files.delete(path)` fails if the path does not exist. Use
`Files.deleteIfExists(path)` if absence is an expected case.

Deleting a non-empty directory requires deleting its contents first. Be
especially careful with recursive deletion: confirm the path and the files
inside it before removing anything.

### List a directory

`Files.list` returns a stream that must be closed:

```java
try (Stream<Path> entries = Files.list(folder)) {
    entries.forEach(System.out::println);
}
```

Add `import java.util.stream.Stream;` for this Java 8-compatible form.
This lists only immediate entries, not the contents of nested directories.
`Files.walk(folder)` can traverse nested directories; close its returned stream
with `try`-with-resources too.

## 6. Handle I/O errors thoughtfully

File operations can fail for many normal reasons: a path may be wrong, a file
may be missing, permissions may be denied, or a disk may be unavailable.
Most methods in `Files` and most stream operations report these failures with
`IOException` or a subclass.

- Use `try`-with-resources to close opened resources.
- Let a method declare `throws IOException` when its caller should decide how
  to respond.
- At an application boundary, catch the exception and show a useful message or
  log the failure.
- Do not catch an exception and pretend the read or write succeeded.
- Avoid hard-coding machine-specific absolute paths in reusable programs.

## 7. What serialization does

**Serialization** converts an object graph into a sequence of bytes.
**Deserialization** reconstructs objects from those bytes.

Java's built-in object serialization uses `Serializable` and the
`ObjectOutputStream` / `ObjectInputStream` classes. It can be useful for simple
Java-only exercises or controlled internal data, but it is a legacy format
with compatibility and security concerns. For data that needs to be shared
between programs or kept for a long time, consider a documented format such as
JSON or a database instead.

### A small serializable class

```java
import java.io.Serializable;

public class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int age;

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
```

`Serializable` is a marker interface: it has no methods to implement.
`serialVersionUID` is a version identifier for the serialized class. Keeping it
explicit helps Java detect incompatible class changes when reading older data.
It does not guarantee that any class change will be compatible.

By default, non-static, non-transient fields are serialized. Static fields
belong to the class, not an individual object, and are not serialized.
Mark a field `transient` if it should be left out, for example a temporary
cache or a value that should be recalculated:

```java
private transient String temporaryToken;
```

Do not use `transient` as a substitute for protecting a secret in a file; the
remaining serialized data may still need access controls or encryption.

## 8. Serialize and deserialize an object

The following methods save and load one `Person` object:

```java
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class PersonStorage {
    public static void save(Person person, Path path) throws IOException {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(Files.newOutputStream(path))) {
            output.writeObject(person);
        }
    }

    public static Person load(Path path)
            throws IOException, ClassNotFoundException {
        try (ObjectInputStream input =
                     new ObjectInputStream(Files.newInputStream(path))) {
            Object value = input.readObject();
            return (Person) value;
        }
    }
}
```

`writeObject` writes an object and the other objects it refers to. `readObject`
returns `Object`, so a cast is needed when retrieving the expected type. A
wrong type causes `ClassCastException`; a missing class can cause
`ClassNotFoundException`. Both are real failure cases, not success defaults.

The example assumes the file is trusted and was written in a compatible
environment. **Do not deserialize data from an untrusted source** using
`ObjectInputStream`. Deserialization can construct complex object graphs and
may execute code in classes involved in the process.

## 9. Safer deserialization

The safest rule is: do not use Java object deserialization for untrusted input.
If it is necessary for a controlled use case, limit which classes may be read
and apply limits to the object graph. Java 9 and later provide
`ObjectInputFilter`.

For the `Person` example above, a narrow filter could look like this:

```java
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public static Person loadTrustedPerson(Path path)
        throws IOException, ClassNotFoundException {
    try (ObjectInputStream input =
                 new ObjectInputStream(Files.newInputStream(path))) {
        input.setObjectInputFilter(info -> {
            if (info.depth() > 5
                    || info.references() > 100
                    || info.streamBytes() > 1_000_000) {
                return ObjectInputFilter.Status.REJECTED;
            }

            Class<?> type = info.serialClass();
            if (type == null) {
                return ObjectInputFilter.Status.UNDECIDED;
            }
            if (type == Person.class || type == String.class) {
                return ObjectInputFilter.Status.ALLOWED;
            }
            return ObjectInputFilter.Status.REJECTED;
        });

        Object value = input.readObject();
        if (!(value instanceof Person)) {
            throw new IOException("The file does not contain a Person.");
        }
        return (Person) value;
    }
}
```

The filter is deliberately narrow; if the serialized class later contains
another object type, that type must be reviewed before it is allowed. The
limits are example values, not universal settings. Choose limits for the
application and test them. A filter reduces risk but does not make
deserialization of arbitrary untrusted data safe.

Java 8 does not have `ObjectInputFilter`. For Java 8 applications, do not read
untrusted serialized data; prefer a safer data format and validate the parsed
input.

## 10. Quick checklist

- Is the data text? Use a `Reader` / `Writer` and specify UTF-8.
- Is the data binary? Use an `InputStream` / `OutputStream`.
- Is it a small text file? `Files.readString` / `Files.writeString` (Java 11+)
  or `Files.readAllLines` may be convenient.
- Is it large or line-oriented? Use `BufferedReader` / `BufferedWriter`.
- Are resources closed? Use `try`-with-resources.
- Are directories created as needed? Use `Files.createDirectories`.
- Could writing replace existing data? Choose `TRUNCATE_EXISTING` or `APPEND`
  intentionally.
- Is the input serialized data untrusted? Do not deserialize it. If controlled
  deserialization is required on Java 9+, use a restrictive filter and limits.
- Does the data need long-term compatibility or exchange with other systems?
  Prefer a documented format instead of Java object serialization.
