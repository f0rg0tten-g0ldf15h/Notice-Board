package com.texas.Notices.Controllers;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;

final class FileResponseHelper {

    private FileResponseHelper() {
    }

    static ResponseEntity<Resource> inline(Resource file) {
        MediaType mediaType = MediaTypeFactory
                .getMediaType(file)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        ContentDisposition.Builder disposition = ContentDisposition.inline();
        if (file.getFilename() != null) {
            disposition.filename(file.getFilename());
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.build().toString())
                .body(file);
    }
}
