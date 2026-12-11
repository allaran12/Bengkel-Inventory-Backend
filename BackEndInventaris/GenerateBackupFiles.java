import java.nio.file.*;

public class GenerateBackupFiles {
    public static void main(String[] args) throws Exception {
        String basePath = "src/main/java/com/bengkel/inventory/module/backup";
        
        // DTO files
        Files.write(
            Paths.get(basePath, "dto", "BackupResponse.java"),
            ("package com.bengkel.inventory.module.backup.dto;\n\n" +
            "import java.time.Instant;\n\n" +
            "public record BackupResponse(\n" +
            "    String filename,\n" +
            "    long sizeBytes,\n" +
            "    Instant createdAt\n" +
            ") {}").getBytes()
        );
        
        Files.write(
            Paths.get(basePath, "dto", "RestoreRequest.java"),
            ("package com.bengkel.inventory.module.backup.dto;\n\n" +
            "public record RestoreRequest(String filename) {}").getBytes()
        );
        
        // Service files
        Files.write(
            Paths.get(basePath, "service", "BackupService.java"),
            ("package com.bengkel.inventory.module.backup.service;\n\n" +
            "import com.bengkel.inventory.module.backup.dto.BackupResponse;\n\n" +
            "public interface BackupService {\n" +
            "    BackupResponse createBackup();\n" +
            "    BackupResponse restore(String filename);\n" +
            "}").getBytes()
        );
        
        System.out.println("Generated basic files. For BackupServiceImpl and BackupController, use NetBeans GUI.");
    }
}