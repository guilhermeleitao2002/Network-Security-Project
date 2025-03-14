package pt.tecnico.sirs.A31.crypto;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class CryptoLibrary {

    private static final String SYM_ALGO = "AES/CBC/PKCS5Padding";
    private static final int SYM_KEY_SIZE = 128;
	private static final String ASYM_ALGO = "RSA";
    private static final String SIGNATURE_ALGO = "SHA256withRSA";

    // Generate an IV
    public static IvParameterSpec generateIV() {
        SecureRandom random = new SecureRandom();
        byte[] iv = new byte[16];
        random.nextBytes(iv);
        return new IvParameterSpec(iv);
    }

    
    // Method to calculate HMAC
    public static byte[] calculateHMAC(byte[] data, Key key) throws Exception {
        // Create a MAC object with HmacSHA256
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        
        // Initialize the MAC with the key
        mac.init(key);
        
        // Calculate the HMAC
        byte[] hmac = mac.doFinal(data);
        
        return hmac;
    }
    
    public static String generateNonce() {
        SecureRandom random = new SecureRandom();
        byte[] nonce = new byte[16];
        random.nextBytes(nonce);
        return Base64.getEncoder().encodeToString(nonce);
    }
    
    public static PublicKey getPublicKeyFromString(String publicKey) throws Exception {
        byte[] publicBytes = Base64.getDecoder().decode(publicKey);
        java.security.spec.X509EncodedKeySpec keySpec = new java.security.spec.X509EncodedKeySpec(publicBytes);
        java.security.KeyFactory keyFactory = java.security.KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }
    
    // Method to sign the JSON string with the private key
    public static byte[] signData(byte[] bytes, PrivateKey privateKey) throws Exception {
        // Create a Signature object with SHA256withRSA
        Signature signature = Signature.getInstance(SIGNATURE_ALGO);

        // Sign the data
        signature.initSign(privateKey);
        signature.update(bytes);
        byte[] signedBytes = signature.sign();

        // Return the signature as a Base64 encoded string
        return signedBytes;
    }
    
    // Method to verify the signature of the JSON string
    public static boolean verifySignature(byte[] bytes, String signature, PublicKey publicKey) throws Exception {
        
        // Create a Signature object with SHA256withRSA
        Signature sig = Signature.getInstance(SIGNATURE_ALGO);

        // Verify the signature
        sig.initVerify(publicKey);
        sig.update(bytes);
        byte[] signatureBytes = Base64.getDecoder().decode(signature);
        return sig.verify(signatureBytes);
    }

    public static boolean verifySignature(byte[] bytes, byte[] signature, String publicKeyString) throws Exception {

        // Create a PublicKey object from the string
        PublicKey publicKey = getPublicKeyFromString(publicKeyString);

        // Create a Signature object with SHA256withRSA
        Signature sig = Signature.getInstance(SIGNATURE_ALGO);

        // Verify the signature
        sig.initVerify(publicKey);
        sig.update(bytes);
        return sig.verify(signature);
    }

    // Method to verify HMAC
    public static boolean verifyHMAC(byte[] data, byte[] receivedHMAC, Key key) throws Exception {
        // Calculate a new HMAC from the provided data using the key
        byte[] calculatedHMAC = calculateHMAC(data, key);

        // Compare the calculated HMAC with the received HMAC in constant time
        return java.security.MessageDigest.isEqual(calculatedHMAC, receivedHMAC);
    }


    // Encrypt data with CBC
    public static byte[] encryptDataAES(byte[] data, SecretKey key, IvParameterSpec iv) throws Exception {
        // Create and initialize the cipher
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance(SYM_ALGO);
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key, iv);

        // Encrypt the data
        byte[] cipherText = cipher.doFinal(data);

        return cipherText;
    }

    // Decrypt data with CBC
    public static byte[] decryptDataAES(byte[] data, Key key, IvParameterSpec iv) throws Exception {
        // Create and initialize the cipher
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance(SYM_ALGO);
        cipher.init(javax.crypto.Cipher.DECRYPT_MODE, key, iv);

        // Decrypt the data
        byte[] decryptedData = cipher.doFinal(data);

        return decryptedData;
    }

    // Encrypt data RSA - Public Key
    public static byte[] encryptDataRSA(byte[] data, PublicKey key) throws Exception {
        // Create and initialize the cipher
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance(ASYM_ALGO);
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key);

        // Encrypt the data
        byte[] cipherText = cipher.doFinal(data);

        return cipherText;
    }

    // Decrypt data RSA - Private Key
    public static byte[] decryptDataRSA(byte[] data, PrivateKey key) throws Exception {
        // Create and initialize the cipher
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance(ASYM_ALGO);
        cipher.init(javax.crypto.Cipher.DECRYPT_MODE, key);

        // Decrypt the data
        byte[] decryptedData = cipher.doFinal(data);

        return decryptedData;
    }

    // Generate a new symmetric key
    public static SecretKey generateSymmetricKey() throws Exception {
        // Create a key generator for AES
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");

        // Generate a key
        keyGen.init(SYM_KEY_SIZE);
        SecretKey key = keyGen.generateKey();

        return key;
    }

    public static String encodeBase64(String data) {
        return Base64.getEncoder().encodeToString(data.getBytes());
    }

    // Encrypt symmetric key with RSA
    public static byte[] encryptSymmetricKey(SecretKey key, PublicKey publicKey) throws Exception {
        // Create and initialize the cipher
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance(ASYM_ALGO);
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, publicKey);

        // Encrypt the key
        byte[] encryptedKey = cipher.doFinal(key.getEncoded());

        // Transform the encrypted key into a Base64 encoded string
        String encryptedKeyBase64 = Base64.getEncoder().encodeToString(encryptedKey);

        return encryptedKeyBase64.getBytes();
    }

    // Decrypt symmetric key with RSA
    public static SecretKey decryptSymmetricKey(byte[] encryptedKeyEncoded, PrivateKey privateKey) throws Exception {

        //Decode base64
        byte[] encryptedKey = Base64.getDecoder().decode(encryptedKeyEncoded);

        // Create and initialize the cipher
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance(ASYM_ALGO);
        cipher.init(javax.crypto.Cipher.DECRYPT_MODE, privateKey);

        // Decrypt the key
        byte[] decryptedKey = cipher.doFinal(encryptedKey);

        // Create a SecretKey from the decrypted key
        SecretKey key = new javax.crypto.spec.SecretKeySpec(decryptedKey, "AES");

        return key;
    }

    public static PrivateKey loadPrivateKey(String key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(key);
        java.security.spec.PKCS8EncodedKeySpec spec = new java.security.spec.PKCS8EncodedKeySpec(keyBytes);
        java.security.KeyFactory kf = java.security.KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }

    public static PublicKey loadPublicKey(String key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(key);
        java.security.spec.X509EncodedKeySpec spec = new java.security.spec.X509EncodedKeySpec(keyBytes);
        java.security.KeyFactory kf = java.security.KeyFactory.getInstance("RSA");
        return kf.generatePublic(spec);
    }

    public static SecretKey loadSymmetricKey(String key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(key);
        return new javax.crypto.spec.SecretKeySpec(keyBytes, "AES");
    }

    public static String savePrivateKey(PrivateKey key) throws Exception {
        byte[] keyBytes = key.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static String savePublicKey(PublicKey key) throws Exception {
        byte[] keyBytes = key.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static String saveSymmetricKey(SecretKey key) throws Exception {
        byte[] keyBytes = key.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    private static byte[] readFile(String path) throws FileNotFoundException, IOException {
		FileInputStream fis = new FileInputStream(path);
		byte[] content = new byte[fis.available()];
		fis.read(content);
		fis.close();
		return content;
	}


    public static PrivateKey readPrivateKey(String privateKeyPath) throws Exception {
        byte[] privEncoded = readFile(privateKeyPath); 
		PKCS8EncodedKeySpec privSpec = new PKCS8EncodedKeySpec(privEncoded);
		KeyFactory keyFacPriv = KeyFactory.getInstance(ASYM_ALGO);
		PrivateKey priv = keyFacPriv.generatePrivate(privSpec);
        return priv;
    } 

    public static PublicKey readPublicKey(String publicKeyPath) throws Exception {
        byte[] pubEncoded = readFile(publicKeyPath);
		X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(pubEncoded);
		KeyFactory keyFacPub = KeyFactory.getInstance(ASYM_ALGO);
		PublicKey pub = keyFacPub.generatePublic(pubSpec);
        return pub;
    }

    // Protect function to encrypt message and sign it
    public static JsonObject protect(JsonObject messageFile, PublicKey publicKey, PrivateKey privateKey) throws Exception {

        JsonObject protectedFile = new JsonObject();
        SecretKey symKey = generateSymmetricKey();
        IvParameterSpec iv = generateIV();

        // Encrypt each key-value pair in the messageFile
        for (String key : messageFile.keySet()) {
            JsonElement value = messageFile.get(key);
            if (key.equals("content")) {
                // Assuming 'content' is the field to encrypt with AES
                String valueStr = value.getAsString();
                byte[] encryptedValue = encryptDataAES(valueStr.getBytes(), symKey, iv);
                protectedFile.addProperty(key, Base64.getEncoder().encodeToString(encryptedValue));
            } else {
                // Leave other fields as is (primitive types)
                protectedFile.add(key, value);
            }
        }

        // Sign the message (the protected JSON object as a string)
        byte[] messageBytes = protectedFile.toString().getBytes();
        byte[] signature = signData(messageBytes, privateKey);

        // Encrypt the symmetric key with the public key
        byte[] encryptedSymKey = encryptSymmetricKey(symKey, publicKey);

        // Add metadata to the protected file (IV, encrypted symmetric key, signature)
        protectedFile.addProperty("iv", Base64.getEncoder().encodeToString(iv.getIV()));
        protectedFile.addProperty("symKeyEncrypted", Base64.getEncoder().encodeToString(encryptedSymKey));
        protectedFile.addProperty("signature", Base64.getEncoder().encodeToString(signature));

        return protectedFile;
    }

    public static JsonObject protectGroup(JsonObject messageFile, SecretKey groupKey, PrivateKey privateKey) throws Exception {

        JsonObject protectedFile = new JsonObject();
        IvParameterSpec iv = generateIV();

        // Encrypt each key-value pair in the messageFile
        for (String key : messageFile.keySet()) {
            JsonElement value = messageFile.get(key);
            if (key.equals("content")) {
                // Assuming 'content' is the field to encrypt with AES
                String valueStr = value.getAsString();
                byte[] encryptedValue = encryptDataAES(valueStr.getBytes(), groupKey, iv);
                protectedFile.addProperty(key, Base64.getEncoder().encodeToString(encryptedValue));
            } else {
                // Leave other fields as is (primitive types)
                protectedFile.add(key, value);
            }
        }

        // Sign the message (the protected JSON object as a string)
        byte[] messageBytes = protectedFile.toString().getBytes();
        byte[] signature = signData(messageBytes, privateKey);



        // Add metadata to the protected file (IV, encrypted symmetric key, signature)
        protectedFile.addProperty("iv", Base64.getEncoder().encodeToString(iv.getIV()));
        protectedFile.addProperty("signature", Base64.getEncoder().encodeToString(signature));

        return protectedFile;
    }

    public static JsonObject unprotect(JsonObject protectedFile, PrivateKey privateKey, PublicKey publicKey) throws Exception {
        // Extract the IV
        IvParameterSpec iv = new IvParameterSpec(Base64.getDecoder().decode(protectedFile.get("iv").getAsString()));
        // Extract the encrypted symmetric key and decrypt it
        byte[] encryptedSymKey = Base64.getDecoder().decode(protectedFile.get("symKeyEncrypted").getAsString().getBytes());
        SecretKey symKey = decryptSymmetricKey(encryptedSymKey, privateKey);
    
    
        // Recreate the original message array
        JsonObject originalMessage = new JsonObject();
    
        for (String key : protectedFile.keySet()) {
            if (key.equals("iv") || key.equals("symKeyEncrypted") || key.equals("signature") || key.equals("isGroupMessage")
                    || key.equals("senderPublicKey")) {
                // Skip metadata fields
                continue;
            }
    
            JsonElement value = protectedFile.get(key);
    
            if (key.equals("content")) {
                // Decrypt the content field using AES
                String encryptedValueBase64 = value.getAsString();
                byte[] encryptedValue = Base64.getDecoder().decode(encryptedValueBase64);
                byte[] decryptedValue = decryptDataAES(encryptedValue, symKey, iv);
                originalMessage.addProperty(key, new String(decryptedValue));
            } else {
                // Add other fields as-is
                originalMessage.add(key, value);
            }
        }

        JsonObject fileToVerifySignature = new JsonObject();
        fileToVerifySignature.addProperty("sender", protectedFile.get("sender").getAsString());
        fileToVerifySignature.addProperty("receiver", protectedFile.get("receiver").getAsString());
        fileToVerifySignature.addProperty("timestamp", protectedFile.get("timestamp").getAsString());
        fileToVerifySignature.addProperty("content", protectedFile.get("content").getAsString());
        fileToVerifySignature.addProperty("sequenceNumber", protectedFile.get("sequenceNumber").getAsInt());
        String signature = protectedFile.get("signature").getAsString();
        protectedFile.remove("signature");
  
        if (!verifySignature(fileToVerifySignature.toString().getBytes(), signature, publicKey)) {
            throw new Exception("Signature is not valid");
        }
    
        return originalMessage;
    }

    public static Boolean check(JsonObject json, PublicKey publicKey) throws Exception {
        // Get the signature from the JSON object
        String signature = json.getAsJsonPrimitive("signature").getAsString();
        byte[] encryptedMessage = json.getAsJsonArray("encryptedMessage").toString().getBytes();
        return verifySignature(encryptedMessage, signature, publicKey);
    }
}

