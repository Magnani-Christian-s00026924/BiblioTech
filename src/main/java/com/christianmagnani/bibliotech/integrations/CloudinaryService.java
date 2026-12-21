package com.christianmagnani.bibliotech.integrations;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.ExternalServiceException;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

/**
 * Upload delle immagini su Cloudinary.
 * Il principio e' quello di delega delle slide: il backend non salva i file,
 * li manda a un servizio specializzato e conserva solo l'URL che riceve indietro.
 */
@Service
public class CloudinaryService {

    private static final long MAX_BYTE = 5L * 1024 * 1024;   // 5 MB
    private static final List<String> TIPI_AMMESSI =
            List.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /**
     * @param cartella sottocartella su Cloudinary (es. "bibliotech/avatars")
     * @return l'URL https dell'immagine caricata
     */
    public String upload(MultipartFile file, String cartella) {
        validate(file);
        try {
            Map<?, ?> risultato = cloudinary.uploader().upload(file.getBytes(),
            ObjectUtils.asMap("folder", cartella,"resource_type", "image"));

            Object url = risultato.get("secure_url");
            if (url == null) url = risultato.get("url");
            if (url == null)
                throw new ExternalServiceException("Cloudinary non ha restituito l'URL dell'immagine");

            return url.toString();

        } catch (IOException ex) {
            throw new BadRequestException("Impossibile leggere il file caricato: " + ex.getMessage());
        } catch (ExternalServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalServiceException(
                    "Caricamento su Cloudinary non riuscito. Riprova più tardi", ex);
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new BadRequestException("Nessun file ricevuto: usa il campo 'file' in multipart/form-data");

        if (file.getSize() > MAX_BYTE)
            throw new BadRequestException("Il file supera i 5 MB consentiti ("
                    + (file.getSize() / 1024 / 1024) + " MB)");

        String tipo = file.getContentType();
        if (tipo == null || !TIPI_AMMESSI.contains(tipo.toLowerCase()))
            throw new BadRequestException("Formato non ammesso: " + tipo
                    + ". Sono accettati JPEG, PNG, WEBP e GIF");
    }
}
