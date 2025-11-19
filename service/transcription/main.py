from faster_whisper import WhisperModel
from flask import Flask, request, jsonify
import os
import io
import logging

app = Flask(__name__)

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Load Whisper model (small model for MVP, low resource usage)
model_size = os.getenv("WHISPER_SIZE", "tiny")  # Default to int8
logger.debug(f"Loading Whisper {model_size}")
try:
    model = WhisperModel(model_size, device="cpu", compute_type="int8")  # CPU for MVP; swap to "cuda" later
    logger.debug("Model loaded successfully")
except Exception as e:
    logger.error(f"Failed to load model: {e}")
    raise

@app.route("/health", methods=["GET"])
def health():
    return {"status": "healthy"}, 200

@app.route("/transcribe", methods=["POST"])
def transcribe_audio():
    logger.info("Received transcription request")
    if "audio" not in request.files:
        logger.error("No audio file provided")
        return jsonify({"error": "No audio file provided"}), 400
    
    audio_file = request.files["audio"]
    # audio_path = f"/tmp/{audio_file.filename}"
    # audio_file.save(audio_path)
    # logger.info("Saved audio file: %s", audio_path)
    audio_bytes = io.BytesIO(audio_file.read())

    try:
        logger.info("Transcribing audio with Whisper")
        segments, info = model.transcribe(
            audio_bytes,
            beam_size=5,
            language=None,  # Auto-detect with None
            word_timestamps=True
        )
        text = " ".join(seg.text for seg in segments).strip()

        if not text:
            logger.error("No transcription produced")
            return jsonify({"error": "No transcription produced"}), 400
        logger.info("Transcription successful: %s", text)
        return jsonify({"transcription": text}), 200
    except Exception as e:
        logger.error("Transcription error: %s", str(e))
        return jsonify({"error": f"Transcription error: {str(e)}"}), 500
    # finally:
    #     os.remove(audio_path)
    #     logger.info("Deleted temporary audio file: %s", audio_path)

if __name__ == "__main__":
    port = int(os.getenv("PORT", 5000))
    app.run(host="0.0.0.0", port=port)
