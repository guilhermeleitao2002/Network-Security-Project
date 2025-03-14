package pt.tecnico.sirs.A31.client;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.List;
import java.util.Map;

import pt.tecnico.sirs.A31.crypto.CryptoLibrary;


public class ClientParser {

    public static void parseConfigFile(String filePath, Map<String, PublicKey> publicKeys, Map<String, PrivateKey> privateKeys) throws Exception {
        List<String> lines = Files.readAllLines(Paths.get(filePath));
        
        int index = 0;
        // Parse public keys
        int publicKeyCount = Integer.parseInt(lines.get(index++));
        for (int i = 0; i < publicKeyCount; i++) {
            String[] parts = lines.get(index++).split(", ");
            String name = parts[0];
            String publicKeyPath = parts[1];
            PublicKey publicKey = CryptoLibrary.readPublicKey(publicKeyPath);
            publicKeys.put(name, publicKey);
        }

        // Parse private keys
        int privateKeyCount = Integer.parseInt(lines.get(index++));
        for (int i = 0; i < privateKeyCount; i++) {
            String[] parts = lines.get(index++).split(", ");
            String name = parts[0];
            String privateKeyPath = parts[1];
            PrivateKey privateKey = CryptoLibrary.readPrivateKey(privateKeyPath);
            privateKeys.put(name, privateKey);
        }
    }

}
