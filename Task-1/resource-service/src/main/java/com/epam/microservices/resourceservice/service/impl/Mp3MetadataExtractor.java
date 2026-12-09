package com.epam.microservices.resourceservice.service.impl;

import java.io.IOException;
import java.util.Locale;

import org.apache.tika.exception.TikaException;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.mp3.Mp3Parser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

@Component
class Mp3MetadataExtractor {

    Tags extract(byte[] audio) {
        if (audio == null || audio.length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MP3 file is empty");
        }

        Metadata metadata = new Metadata();
        try (TikaInputStream stream = TikaInputStream.get(audio)) {
            new Mp3Parser().parse(stream, new DefaultHandler(), metadata, new ParseContext());
        } catch (IOException | SAXException | TikaException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid MP3 file", exception);
        }

        String seconds = metadata.get(XMPDM.DURATION);
        String version = metadata.get("mp3:version");
        if (seconds == null || version == null || !version.startsWith("MPEG 3 Layer III ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid MP3 file");
        }
        long duration = (long) Double.parseDouble(seconds);
        return new Tags(metadata.get(TikaCoreProperties.TITLE), metadata.get(XMPDM.ARTIST),
                metadata.get(XMPDM.ALBUM), String.format(Locale.ROOT, "%02d:%02d", duration / 60, duration % 60),
                metadata.get(XMPDM.RELEASE_DATE));
    }

    record Tags(String name, String artist, String album, String duration, String year) {}
}
