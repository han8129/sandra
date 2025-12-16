package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.dto.TranscriptionResponse;
import vn.hanu.fit.ati.sandra.dto.TranscriptionServiceResponse;
import vn.hanu.fit.ati.sandra.exception.TranscriptionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@Slf4j
public class TranscriptionService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${service.transcription.url}")
    private String serviceUrl;

    public String transcribe(MultipartFile audio) throws IOException {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("audio", new MultipartInputStreamResource(audio));

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        return execute(request);
    }

    private String execute(HttpEntity<MultiValueMap<String, Object>> request) {
        long start = System.currentTimeMillis();

        try {
            ResponseEntity<TranscriptionServiceResponse> rsp = restTemplate.exchange(
                    serviceUrl, HttpMethod.POST, request, TranscriptionServiceResponse.class);

            if (rsp.getStatusCode() != HttpStatus.OK || rsp.getBody() == null) {
                throw new TranscriptionException("Unexpected response: " + rsp.getStatusCode());
            }

            TranscriptionServiceResponse body = rsp.getBody();
            if (body.error() != null) {
                throw new TranscriptionException("Transcription error: " + body.error());
            }

            log.info("Transcription succeeded | {} ms | {} chars | file={}",
                    System.currentTimeMillis() - start,
                    body.transcription().length(),
                    body.transcription().substring(0, Math.min(50, body.transcription().length())) + "...");

            return body.transcription();

        } catch (HttpStatusCodeException ex) {
            log.error("Transcription HTTP failure | status={} | {} ms | file={}",
                    ex.getStatusCode(), System.currentTimeMillis() - start,
                    request.getBody().getFirst("audio"), ex);
            throw new TranscriptionException("Transcription service failed", ex);

        } catch (ResourceAccessException ex) {
            log.error("Transcription unreachable | {} ms | url={}",
                    System.currentTimeMillis() - start, serviceUrl, ex);
            throw new TranscriptionException("Cannot reach transcription service", ex);
        }
    }

    private static class MultipartInputStreamResource extends InputStreamResource {
        private final MultipartFile file;

        MultipartInputStreamResource(MultipartFile file) throws IOException {
            super(file.getInputStream());
            this.file = file;
        }

        @Override public String getFilename() { return file.getOriginalFilename(); }
        @Override public long contentLength() { return file.getSize(); }
        @Override public String getDescription() {
            return "MultipartFile[" + file.getOriginalFilename() + "]";
        }
    }
}
