package pt.tecnico.sirs.A31.crypto;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import static javax.xml.bind.DatatypeConverter.printHexBinary;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class CryptoApp {

    private static final String ASYM_ALGO = "RSA";

    public static void main(String[] args) throws Exception {

        // check args
        if (args.length < 1) {
            System.err.println("Usage: criptoLibrary [p|u]");
            return;
        }
        if (args[0].equals("p") && args.length < 5) {
            System.err.println("Usage: wrong args");
            return;
        }
        if (args[0].equals("u") && args.length < 4) {
            System.err.println("Usage: wrong args");
            return;
        }
        
        final String mode = args[0];
        if (mode.toLowerCase().startsWith("p")) {
            String messageFilePath = args[1];
            String publicKeyPath = args[2];
            String privateKeyPath = args[3];
            String outputFilePath = args[4];
            
            JsonObject message = readJsonFromFile(messageFilePath);
            PublicKey publicKey = readPublicKey(publicKeyPath);
            PrivateKey privateKey = readPrivateKey(privateKeyPath);

            JsonObject protectedFile =  CryptoLibrary.protect(message, publicKey, privateKey);

            writeJsonToFile(protectedFile, outputFilePath);

        }
        else if (mode.toLowerCase().startsWith("u")) {
            String protectedFilePath = args[1];
            String privateKeyPath = args[2];
            String publicKeyPath = args[3];
            String outputFilePath = args[4];

            JsonObject protectedFile = readJsonFromFile(protectedFilePath);
            PrivateKey privateKey = readPrivateKey(privateKeyPath);
            PublicKey publicKey = readPublicKey(publicKeyPath);

            JsonObject message = CryptoLibrary.unprotect(protectedFile, privateKey, publicKey);

            writeJsonToFile(message, outputFilePath);
        }
        else if (mode.toLowerCase().startsWith("c")) {
            String protectedFilePath = args[1];
            String publicKeyPath = args[2];

            JsonObject protectedFile = readJsonFromFile(protectedFilePath);
            PublicKey publicKey = readPublicKey(publicKeyPath);

            if (CryptoLibrary.check(protectedFile, publicKey)) {
                System.out.println("Signature is valid.");
            } else {
                System.out.println("Signature is invalid.");
            }


        }
        else {
            System.out.println("ERROR: mode error");
        }
        System.out.println("Done.");
    }

    // Function to read JSON from a file
    private static JsonObject readJsonFromFile(String filePath) throws Exception {
        try (java.io.FileReader reader = new java.io.FileReader(filePath)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }


    // Function to write a JsonObject to a file
    public static void writeJsonToFile(JsonObject jsonObject, String filePath) {
        try (FileWriter fileWriter = new FileWriter(filePath)) {
            // Create Gson instance with disable HTML escaping
            Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()  // This prevents escaping of quotes
                .create();
            
            gson.toJson(jsonObject, fileWriter);
            System.out.println("JSON written to file: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to write JSON to file.");
        }
    }
    
    private static byte[] readFile(String path) throws FileNotFoundException, IOException {
		FileInputStream fis = new FileInputStream(path);
		byte[] content = new byte[fis.available()];
		fis.read(content);
		fis.close();
		return content;
	}


    // Read the private key from the file
    public static PrivateKey readPrivateKey(String privateKeyPath) throws Exception {
        byte[] privEncoded = readFile(privateKeyPath); 
		PKCS8EncodedKeySpec privSpec = new PKCS8EncodedKeySpec(privEncoded);
		KeyFactory keyFacPriv = KeyFactory.getInstance(ASYM_ALGO);
		PrivateKey priv = keyFacPriv.generatePrivate(privSpec);
        return priv;
    }

    // Read the public key from the file
    public static PublicKey readPublicKey(String publicKeyPath) throws Exception {
        byte[] pubEncoded = readFile(publicKeyPath);
		X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(pubEncoded);
		KeyFactory keyFacPub = KeyFactory.getInstance(ASYM_ALGO);
		PublicKey pub = keyFacPub.generatePublic(pubSpec);
        return pub;
    }

    public static SecretKey readSymKey(String keyPath) throws Exception {
        System.out.println("Reading key from file " + keyPath + " ...");

        // Read the key from the file as bytes
        FileInputStream fis = new FileInputStream(keyPath);
        byte[] encoded = new byte[fis.available()];
        fis.read(encoded);
        fis.close();

        // Print the key in hex format for debugging purposes
        System.out.println("Key (Hex):");
        System.out.println(printHexBinary(encoded));

        // Create a SecretKeySpec for AES with the correct algorithm
        SecretKeySpec keySpec = new SecretKeySpec(encoded, "AES");

        return keySpec;
    }
    
}
