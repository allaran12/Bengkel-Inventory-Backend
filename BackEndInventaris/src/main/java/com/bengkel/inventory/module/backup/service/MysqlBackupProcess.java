package com.bengkel.inventory.module.backup.service;

import com.bengkel.inventory.config.AppProperties;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.stereotype.Component;

@Component
class MysqlBackupProcess {
    private final AppProperties.Backup backup;
    private final DataSourceProperties datasource;

    MysqlBackupProcess(AppProperties properties, DataSourceProperties datasource) {
        this.backup = properties.backup();
        this.datasource = datasource;
    }

    void dump(Path target) throws IOException, InterruptedException {
        URI server = server();
        run(server, backup.mysqldumpPath(), List.of("--single-transaction", "--routines", "--triggers",
                "--no-tablespaces", "--set-gtid-purged=OFF", "--comments", "--dump-date", "--hex-blob", "--", server.getPath().substring(1)),
                ProcessBuilder.Redirect.PIPE, ProcessBuilder.Redirect.to(target.toFile()));
    }

    void restore(Path source) throws IOException, InterruptedException {
        URI server = server();
        run(server, backup.mysqlPath(), List.of("--binary-mode", "--skip-reconnect", "--local-infile=0",
                "--database=" + server.getPath().substring(1)),
                ProcessBuilder.Redirect.from(source.toFile()), ProcessBuilder.Redirect.DISCARD);
    }

    private void run(URI server, String executable, List<String> args,
            ProcessBuilder.Redirect input, ProcessBuilder.Redirect output) throws IOException, InterruptedException {
        Path options = createPrivateFile();
        try {
            String host = server.getHost().replace("[", "").replace("]", "");
            int port = server.getPort() == -1 ? 3306 : server.getPort();
            Files.writeString(options, "[client]\n"
                    + "host=" + quote(host) + "\nport=" + port + "\nprotocol=tcp\n"
                    + "user=" + quote(datasource.getUsername()) + "\n"
                    + "password=" + quote(datasource.getPassword()) + "\n"
                    + "default-character-set=utf8mb4\n");

            ProcessBuilder builder = new ProcessBuilder(executable, "--defaults-extra-file=" + options);
            builder.command().addAll(args);
            builder.environment().keySet().removeAll(List.of("DB_PASSWORD", "MYSQL_PWD", "JWT_SECRET",
                    "ADMIN_PASSWORD_HASH", "BENGKEL_OWNER_PASSWORD_HASH"));
            Process process = builder.redirectInput(input).redirectOutput(output)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            try {
                process.getOutputStream().close();
                if (!process.waitFor(5, TimeUnit.MINUTES)) {
                    throw new IOException("Batas waktu proses MySQL terlampaui");
                }
                if (process.exitValue() != 0) {
                    throw new IOException("Proses MySQL berhenti dengan kode " + process.exitValue());
                }
            } finally {
                if (process.isAlive()) {
                    process.destroyForcibly().onExit().join();
                }
            }
        } finally {
            Files.deleteIfExists(options);
        }
    }

    private URI server() throws IOException {
        String url = datasource.getUrl();
        if (url != null && url.startsWith("jdbc:mysql://")) {
            try {
                URI uri = URI.create(url.substring(5));
                if (uri.getHost() != null && uri.getUserInfo() == null
                        && uri.getPath() != null && uri.getPath().matches("/[a-zA-Z0-9_$-]+")) {
                    return uri;
                }
            } catch (IllegalArgumentException exception) {
                throw new IOException("DB_URL tidak valid untuk proses MySQL");
            }
        }
        throw new IOException("DB_URL cadangan harus menunjuk satu server dan satu database MySQL");
    }

    private static Path createPrivateFile() throws IOException {
        Path directory = Path.of(System.getProperty("java.io.tmpdir"));
        if (Files.getFileStore(directory).supportsFileAttributeView("posix")) {
            return Files.createTempFile(directory, "inventory-mysql-", ".cnf",
                    PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        }
        Path file = Files.createTempFile(directory, "inventory-mysql-", ".cnf");
        try {
            AclFileAttributeView acl = Files.getFileAttributeView(file, AclFileAttributeView.class);
            if (acl == null) {
                throw new IOException("Sistem file tidak mendukung pembatasan akses file opsi");
            }
            acl.setAcl(List.of(AclEntry.newBuilder().setType(AclEntryType.ALLOW)
                    .setPrincipal(acl.getOwner()).setPermissions(EnumSet.allOf(AclEntryPermission.class)).build()));
            return file;
        } catch (IOException | RuntimeException exception) {
            Files.deleteIfExists(file);
            throw exception;
        }
    }

    private static String quote(String value) {
        return "\"" + Objects.toString(value, "").replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t").replace("\b", "\\b") + "\"";
    }
}
