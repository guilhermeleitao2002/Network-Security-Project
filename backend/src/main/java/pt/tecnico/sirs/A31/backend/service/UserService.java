package pt.tecnico.sirs.A31.backend.service;

import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.tecnico.sirs.A31.backend.domain.Session;
import pt.tecnico.sirs.A31.backend.domain.User;
import pt.tecnico.sirs.A31.backend.repository.SessionRepository;
import pt.tecnico.sirs.A31.backend.repository.UserRepository;
import pt.tecnico.sirs.A31.crypto.CryptoLibrary;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionRepository sessionRepository;

    public void registerUser(String istId, String publicKey) {
        if (userRepository.existsByIstid(istId)) {
            System.out.println("DEBUG: User already exists");
            throw new ServiceException(ServiceException.Code.USER_ALREADY_EXISTS, "User already exists");
        }

        User user = new User(istId, publicKey);
        System.out.println("DEBUG: User created OK");
        userRepository.save(user);
    }

    public String loginUser(String istId) {
        User user = userRepository.findByIstid(istId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));

        Session lastSession = user.getSession();
        if (lastSession != null) {
            user.setSession(null);
            sessionRepository.delete(lastSession);
        }

        Session newSession = new Session(user);
        user.setSession(newSession);
        String newChallenge = CryptoLibrary.generateNonce();
        String challengeEncoded = CryptoLibrary.encodeBase64(newChallenge);
        newSession.setChallenge(challengeEncoded);

        System.out.println("DEBUG: New challenge: " + challengeEncoded);

        userRepository.save(user);

        return newSession.getChallenge();
    }

    public void challengeUser(String istid, String signed_challenge) {
        User user = userRepository.findByIstid(istid).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        Session session = user.getSession();
        if (!session.getStatus().equals(Session.Status.PENDING)) {
            System.out.println("DEBUG: No session pending");
            throw new ServiceException(ServiceException.Code.NO_SESSION_PENDING, "No session pending");
        }
        
        try {
            System.out.println("DEBUG: Signed challenge: " + signed_challenge);
            System.out.println("DEBUG: Public Key: " + user.getPublicKey());
            byte[] decodedSignature = Base64.getDecoder().decode(signed_challenge);
            Boolean authenticated = CryptoLibrary.verifySignature(session.getChallenge().getBytes(), decodedSignature, user.getPublicKey());
            if (!authenticated) {
                System.out.println("DEBUG: Challenge wrong signed");
                throw new ServiceException(ServiceException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Exception - Challenge wrong signed");
            throw new ServiceException(ServiceException.Code.AUTHENTICATION_FAILED, "Authentication failed");
        }
        session.activateSession();
    }

    public String getPublicKey (String istId) {
        User user = userRepository.findByIstid(istId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        return user.getPublicKey();
    }
}
