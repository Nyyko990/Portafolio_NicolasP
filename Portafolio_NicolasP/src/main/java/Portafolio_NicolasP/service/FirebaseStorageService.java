package Portafolio_NicolasP.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FirebaseStorageService {

    // Extensiones de imagen permitidas
    private static final Set<String> EXTENSIONES = Set.of("jpg", "jpeg", "png", "gif", "webp");

    // Carpeta base donde se guardan las imágenes, relativa a la raíz del proyecto
    @Value("${app.uploads.dir:uploads}")
    private String uploadsDir;

    // Guarda la imagen en el disco local y devuelve la URL relativa para mostrarla
    public String uploadImage(MultipartFile localFile, String folder, Integer id) throws IOException {
        // Solo letras y números en la carpeta para evitar path traversal
        if (folder == null || !folder.matches("[A-Za-z0-9]+")) {
            throw new IOException("Carpeta inválida: " + folder);
        }

        String originalName = localFile.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase(Locale.ROOT);
        }
        if (!EXTENSIONES.contains(extension)) {
            throw new IOException("Extensión de imagen no permitida: '" + extension + "'. Solo se aceptan jpg, jpeg, png, gif o webp.");
        }

        // Se genera el nombre del archivo con un formato consistente
        String fileName = "img" + getFormattedNumber(id) + "." + extension;

        Path carpeta = Paths.get(uploadsDir, folder).toAbsolutePath().normalize();
        Files.createDirectories(carpeta);
        Files.write(carpeta.resolve(fileName), localFile.getBytes(),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);

        // El parámetro v evita que el navegador muestre la imagen vieja desde caché
        return "/uploads/" + folder + "/" + fileName + "?v=" + System.currentTimeMillis();
    }

    // Genera un string numérico de 14 dígitos rellenado con ceros a la izquierda
    private String getFormattedNumber(long id) {
        return String.format("%014d", id);
    }

    // Implementación futura con Supabase Storage (requiere import java.net.URI, java.net.http.*)
    //
    // @Value("${supabase.url}")
    // private String supabaseUrl;
    // @Value("${supabase.bucket}")
    // private String supabaseBucket;
    // @Value("${supabase.key}")
    // private String supabaseKey;
    // @Value("${supabase.storage.path}")
    // private String supabaseStoragePath;
    //
    // private final HttpClient httpClient = HttpClient.newHttpClient();
    //
    // public String uploadImageSupabase(MultipartFile localFile, String folder, Integer id) throws IOException {
    //     String originalName = localFile.getOriginalFilename();
    //     String extension = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase(Locale.ROOT);
    //     String fileName = "img" + getFormattedNumber(id) + "." + extension;
    //     String ruta = supabaseStoragePath + "/" + folder + "/" + fileName;
    //
    //     HttpRequest request = HttpRequest.newBuilder()
    //             .uri(URI.create(supabaseUrl + "/storage/v1/object/" + supabaseBucket + "/" + ruta))
    //             .header("apikey", supabaseKey)
    //             .header("Authorization", "Bearer " + supabaseKey)
    //             .header("Content-Type", localFile.getContentType())
    //             .header("x-upsert", "true")
    //             .POST(HttpRequest.BodyPublishers.ofByteArray(localFile.getBytes()))
    //             .build();
    //     try {
    //         HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    //         if (response.statusCode() >= 300) {
    //             throw new IOException("Error subiendo a Supabase: " + response.body());
    //         }
    //     } catch (InterruptedException e) {
    //         Thread.currentThread().interrupt();
    //         throw new IOException("Subida a Supabase interrumpida", e);
    //     }
    //
    //     // URL pública del archivo en el bucket
    //     return supabaseUrl + "/storage/v1/object/public/" + supabaseBucket + "/" + ruta;
    // }
}
