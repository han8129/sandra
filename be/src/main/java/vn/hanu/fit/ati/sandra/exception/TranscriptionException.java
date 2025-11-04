package vn.hanu.fit.ati.sandra.exception;

/**
 * Custom unchecked exception for transcription service failures.
 * <p>
 * Used by {@link vn.hanu.fit.ati.sandra.service.TranscriptionService}
 * to wrap:
 * <ul>
 *   <li>HTTP errors (4xx/5xx from Python service)</li>
 *   <li>Connection timeouts</li>
 *   <li>Unexpected response formats</li>
 *   <li>Transcription backend errors (e.g., Whisper failure)</li>
 * </ul>
 * <p>
 * Controllers or global exception handlers can map this to appropriate HTTP status:
 * <pre>{@code
 * @ExceptionHandler(TranscriptionException.class)
 * public ResponseEntity<String> handleTranscriptionError(TranscriptionException ex) {
 *     return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
 *                          .body("Voice transcription unavailable: " + ex.getMessage());
 * }
 * }</pre>
 */
public class TranscriptionException extends RuntimeException {

    public TranscriptionException(String message) {
        super(message);
    }

    public TranscriptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
