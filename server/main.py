import base64
import os
from datetime import datetime
from typing import Optional

from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import padding, rsa
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

app = FastAPI(title = "BAISM CW 5 - Hybrid Encryption Server")

class PublicKeyRequest(BaseModel):
    public_key: str


rsa_public_key: Optional[rsa.RSAPublicKey] = None
aes_key: Optional[bytes] = None


@app.post("/register-key")
def register_key(payload: PublicKeyRequest):
    global rsa_public_key, aes_key
    try:
        der_bytes = base64.b64decode(payload.public_key)
        loaded_key = serialization.load_der_public_key(der_bytes)

        if not isinstance(loaded_key, rsa.RSAPublicKey):
            raise ValueError("Przesłany klucz nie jest kluczem publicznym RSA")

        rsa_public_key = loaded_key
        aes_key = None

        print(f"[INFO] Zarejestrowano klucz publiczny RSA ({rsa_public_key.key_size} bitów).")
        return {"status": "ok"}
    except Exception as exc:
        raise HTTPException(
            status_code = 400,
            detail = f"Błąd dekodowania klucza publicznego: {exc}"
        )


@app.get("/get-secret")
def get_secret():
    global aes_key
    if rsa_public_key is None:
        raise HTTPException(
            status_code = 400,
            detail = "Brak zarejestrowanego klucza publicznego RSA. Wywołaj najpierw POST /register-key."
        )

    if aes_key is None:
        aes_key = AESGCM.generate_key(bit_length = 256)
        print("[INFO] Wygenerowano nowy 256-bitowy klucz AES")

    encrypted_aes = rsa_public_key.encrypt(
        aes_key,
        padding.OAEP(
            mgf = padding.MGF1(algorithm=hashes.SHA256()),
            algorithm = hashes.SHA256(),
            label = None
        )
    )

    encrypted_b64 = base64.b64encode(encrypted_aes).decode("utf-8")
    print("[INFO] Wysłano zaszyfrowany klucz AES.")
    return {"encrypted_secret": encrypted_b64}

@app.get("/get-message")
def get_message():
    if aes_key is None:
        raise HTTPException(
            status_code = 400,
            detail = "Brak uzgodnionego sekretu AES. Wywołaj najpierw GET /get-secret."
        )
    timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

    # Sam tekst ulegnie zmianie (poniższa zmienna plaintext)

    plaintext = f"Pozdrowienia z serwera, czas: {timestamp}"

    iv = os.urandom(12)
    aesgcm = AESGCM(aes_key)
    ciphertext_with_tag = aesgcm.encrypt(iv, plaintext.encode("utf-8"), None)

    combined_payload = iv + ciphertext_with_tag
    payload_b64 = base64.b64encode(combined_payload).decode("utf-8")

    print(f"[INFO] Zaszyfrowano wiadomość: '{plaintext}'")
    return {"ciphertext" : payload_b64}

