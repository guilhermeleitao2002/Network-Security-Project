# A31 MessagIST

# Index

- [A31 MessagIST](#a31-messagist)
- [Index](#index)
  - [1. Introduction](#1-introduction)
    - [1.1. Security Requirements and Secure Document](#11-security-requirements-and-secure-document)
    - [1.2. Application Overview](#12-application-overview)
      - [1.2.1. Register](#121-register)
      - [1.2.2. Login](#122-login)
      - [1.2.3. Send Message](#123-send-message)
      - [1.2.4. Pull Messages](#124-pull-messages)
    - [1.3. Infrastructure](#13-infrastructure)
    - [1.4. Security Challenge](#14-security-challenge)
    - [1.5. Database](#15-database)
  - [2. Project Development](#2-project-development)
    - [2.1. Secure Document Format](#21-secure-document-format)
      - [2.1.1. Design](#211-design)
      - [2.1.2. Implementation](#212-implementation)
    - [2.2. Infrastructure](#22-infrastructure)
      - [2.2.1. Network and Machine Setup](#221-network-and-machine-setup)
      - [2.2.2. Server Communication Security](#222-server-communication-security)
    - [2.3. Security Challenge](#23-security-challenge)
      - [2.3.1. Challenge Overview](#231-challenge-overview)
      - [2.3.2. Attacker Model](#232-attacker-model)
      - [2.3.3. Solution Design and Implementation](#233-solution-design-and-implementation)
  - [3. Conclusion](#3-conclusion)
    - [3.1. Analysis of the security requirements satisfaction](#31-analysis-of-the-security-requirements-satisfaction)
    - [3.2. Possible enhancements in the future](#32-possible-enhancements-in-the-future)
    - [3.3. Value of the project experience](#33-value-of-the-project-experience)
  - [4. Bibliography](#4-bibliography)

## 1. Introduction

A31 MessagIST is an instant messaging application designed for IST students to facilitate secure communication within the IST community. It allows users to send and receive text messages while ensuring privacy and confidentiality.
The application consists of three main components: the client-side application, the backend server and the database. The client-side application is responsible for user interaction, including registration, login and message exchange. The backend server handles user authentication, message storage and retrieval. The database stores user data and messages.

The available functionalities include user registration, login, sending messages and pulling messages. Later, a security challenge was introduced, requiring the implementation of group conversations.

<img src="img/app.png" alt="800" width="800">

### 1.1. Security Requirements and Secure Document

The security requirements for this project are the following:

- **[SR1: Confidentiality]**: Only the sender and receiver of a message can see its content.
- **[SR2: Integrity 1]**: The receiver of a message can verify that the sender did wrote the message.
- **[SR3: Integrity 2]**: It must be possible to detect if there is a missing message or if they are out of order
- **[SR4: Authentication]** Messages are only send to their authenticated recipients.

The content of messages exchanged through MessagIST is treated as sensitive data. It is encrypted to ensure that only the intended sender and receiver can access the content. To ensure integrity, messages are signed by the sender. The message format includes fields for sender, receiver, timestamp, content and sequence number. The content is encrypted using a hybrid encryption approach, explained in detail in section [2.1](#21-secure-document-format). All sent messages are identified by a sequence number, that is tracked by the sender and backend to detect missing or out-of-order messages. The sequence numbers are stored inside a .csv file in the `/resources` directory in the client application. This file has the following format: `sender,receiver,number`

### 1.2. Application Overview

In this section, an overview of the application implementation is provided, including the main functionalities and the communication between the client and the backend server. All of the following schemas omit the gateway for simplicity, the infrastructure section ([2.2](#22-infrastructure)) will present the complete network.

#### 1.2.1. Register

The registration process requires the user to provide its istID and public key. The public key is used by the backend server to verify user identity in login actions. When the user registers, the backend server stores the user's public key and istID in the database. This pair is never changed over time.
The user's private key is securely stored on the client-side and is never shared with the server.

<img src="img/register.png" alt="700" width="500">

#### 1.2.2. Login

The login process requires the user to provide their istID and digital signature of a challenge sent by the server. The server verifies the user's identity by checking the digital signature against the user's public key stored in the database. If the verification is successful, the user receives a token that is used to authenticate future requests.

<img src="img/login.png" alt="800" width="700">

#### 1.2.3. Send Message

To send a message, the user provides the recipient's istID and the message content. The message is encrypted using the recipient's public key and signed using the sender's private key. The encrypted message is then sent to the backend server, which stores it and retrieves it when the recipient pulls its messages.

<img src="img/sendMessage.png" alt="800" width="700">

#### 1.2.4. Pull Messages

To receive messages, the user sends a request to the backend server, providing their istID and a token for authentication. The server retrieves the user's messages whose timestamp is greater than the last pull request and sends them back to the user. The user decrypts the messages using their private key and verifies the sender's signature.

<img src="img/pull.png" alt="800" width="700">

### 1.3. Infrastructure

The chosen networking schema is a star-shaped network with a gateway at the center to centralize traffic, making it easier to monitor and secure communications, especially when considering the possibility of adding tools like an IDS to inspect all packets. It simplifies scalability by allowing new clients, backend systems or databases to connect through the gateway without affecting existing components. Finally, the centralized structure also enhances control over routing and access management, improving reliability and fault isolation.

<img src="img/diagram.png" alt="400" width="500">

### 1.4. Security Challenge

The security challenge introduced group conversations, requiring the implementation of additional confidentiality requirements. This challenge brought new security requirements, including ensuring that only group members can access the content of messages exchanged within the group, that all members can access messages exchanged during their membership, and that system administrators cannot view the content of group messages. The solution to this challenge involves the use and secure management of group keys. This report details the design and implementation of the solution to the security challenge in section [2.3](#23-security-challenge).

### 1.5. Database

The database was implemented using PostgreSQL, which is a relational database. The backend server is stateless, meaning that all the data is stored in the database. When a client receives the acknowledgement of the action, the data is already stored in the database, so there is no risk of data loss. The connection between the backend and the database is secured using TLS, ensuring that the data is encrypted during transmission.

The Entity Relationship Diagram of the database is the following:

<img src="img/erdiagram.png" alt="700" width="700">

## 2. Project Development

### 2.1. Secure Document Format

#### 2.1.1. Design

To address the SR1 (*Only the sender and receiver of a message can see its content.*) requirement, the project uses a custom JSON-based message format that includes the following fields: sender, receiver, timestamp, content and sequence number. The content field of the message is encrypted using AES in CBC mode with PKCS#5 padding. A symmetric key is randomly generated for this purpose. This symmetric key is then encrypted with the receiver's public RSA key, ensuring that only the receiver, with their private RSA key, can decrypt the symmetric key and access the message content. So, a hybrid encryption approach is used to secure the message content.

To ensure integrity (SR2), the message is signed using the sender's private key. The encrypted message is then sent to the receiver, who decrypts the symmetric key using their private key and decrypts the message using the symmetric key.

The following JSON examples illustrate the message format before and after encryption:

Message before encryption:
    
```
{
    "sender": "ist199189",
    "receiver": "ist199335",
    "timestamp": "2024-12-28T13:00:10Z",
    "content": "Hello",
    "seq_number": "0"
} 
``` 
Message after encryption to receiver:
    
```
{
    "sender": "ist199189",         
    "receiver": "ist199335",       
    "timestamp": "2024-12-28T13:00:10Z",  
    "content": "<EncryptedContentAES>",   
    "seq_number": "0"                     
    "signature": "<Digital signature of the previous fields>",  // Digital signature of message using sender's private key
    "iv": <PlainTextIV>                   
    "symKeyEncrypted": "<EncryptedSymKey>",  // Encrypted using receiver pub key
}
```

Encrypted message sent without TLS:

<img src="img/encrypted_message.png" alt="800" width="700">

#### 2.1.2. Implementation

The cryptographic functionalities in this project are implemented using the Java programming language. Specifically, the project utilizes a custom-built cryptographic library defined in the package `pt.tecnico.sirs.A31.crypto`. This library provides methods to address the project’s security requirements, including encryption, decryption, key management and message integrity verification.
 
The CryptoLibrary is designed for secure message exchange and data protection. It includes methods such as `protect()` and `unprotect()` to handle encryption and decryption seamlessly. The protect() method encrypts a JSON object using AES, secures the symmetric key with RSA and signs the data for integrity. The unprotect() method reverses this process, verifying the signature, decrypting the symmetric key and reconstructing the original data.

**Symmetric Encryption**: AES with CBC mode and PKCS#5 padding (AES/CBC/PKCS5Padding). The key size used is 128 bits, generated securely using the Java KeyGenerator class.

**Asymmetric Encryption**: RSA algorithm for encrypting symmetric keys and signing messages, employing secure key pair management.

**Digital Signatures**: SHA256 with RSA (SHA256withRSA) for verifying the integrity and authenticity of data.

**Random Value Generation**: Secure random number generation using Java's SecureRandom class for creating Initialization Vectors (IVs) and nonces.

The main challenge faced during the implementation was to ensure that the conversion between JSON objects and byte arrays was consistent and that the encryption and decryption processes were correctly implemented. This required careful attention to data serialization and deserialization, ensuring that the structure and content of the JSON objects remained intact during the process.

### 2.2. Infrastructure

#### 2.2.1. Network and Machine Setup

__Gateway__

The Gateway server is the central point for all connections, filtering and forwarding traffic between the clients and the Backend and Database servers.
This machine runs a firewall that forwards traffic to the relevant parts of the application, so there is no need for a complex setup.

It redirects all traffic from the outside (in this case the clients) to the Backend on port `8443`, and from the same port on the Backend machine to the outside as long as it is a response to a request from the client.
It's also responsible for the redirection of the traffic from the Backend to the Database server on port `5432`, and from the Database server to the Backend as long as it is a response to a request.

It rejects all other traffic.

| Rule # | Chain       | Protocol | Source          | Destination     | Source Port | Destination Port | State                    | Action     |
|--------|-------------|----------|-----------------|-----------------|-------------|------------------|--------------------------|------------|
| 1      | **INPUT**   | Any      | 127.0.0.1       | 127.0.0.1       | Any         | Any              | Any                      | **ACCEPT** |
| 2      | **INPUT**   | Any      | Any             | Any             | Any         | Any              | Any                      | **REJECT** |
| 3      | **FORWARD** | **TCP**  | **192.168.2.1** | Any             | **8443**    | Any              | **ESTABLISHED, RELATED** | **ACCEPT** |
| 4      | **FORWARD** | **TCP**  | Any             | **192.168.2.1** | Any         | **8443**         | Any                      | **ACCEPT** |
| 5      | **FORWARD** | **TCP**  | **192.168.2.1** | **192.168.3.1** | Any         | **5432**         | Any                      | **ACCEPT** |
| 6      | **FORWARD** | **TCP**  | **192.168.3.1** | **192.168.2.1** | Any         | Any              | **ESTABLISHED, RELATED** | **ACCEPT** |
| 7      | **FORWARD** | Any      | Any             | Any             | Any         | Any              | Any                      | **REJECT** |
| 8      | **OUTPUT**  | Any      | 127.0.0.1       | 127.0.0.1       | Any         | Any              | Any                      | **ACCEPT** |
| 9      | **OUTPUT**  | Any      | Any             | Any             | Any         | Any              | Any                      | **REJECT** |

__Backend__

The Backend server is responsible for handling business logic, processing client requests and communicating with the Database.
It runs a Java application, specifically using Spring Boot to facilitate the development of the RESTful API.

It only communicates with the outside on port `8443` and only sends responses to requests made by the clients from that same port.
Conversely, it sends packets to the Database server on port `5432` and only accepts responses to requests made by itself. This is useful, for example, to help avoid Database impersonation attacks where the fake database server initiates a connection to the Backend.

It rejects all other traffic.

| Rule # | Chain      | Protocol | Source            | Destination      | Source Port | Destination Port | State                    | Action     |
|--------|------------|----------|-------------------|------------------|-------------|------------------|--------------------------|------------|
| 1      | **INPUT**  | Any      | 127.0.0.1         | 127.0.0.1        | Any         | Any              | Any                      | **ACCEPT** |
| 2      | **INPUT**  | **TCP**  | **192.168.3.1**   | **192.168.2.1**  | Any         | Any              | **ESTABLISHED, RELATED** | **ACCEPT** |
| 3      | **INPUT**  | **TCP**  | Any               | **192.168.2.1**  | Any         | **8443**         | Any                      | **ACCEPT** |
| 4      | **INPUT**  | Any      | Any               | Any              | Any         | Any              | Any                      | **REJECT** |
| 5      | **OUTPUT** | Any      | 127.0.0.1         | 127.0.0.1        | Any         | Any              | Any                      | **ACCEPT** |
| 6      | **OUTPUT** | **TCP**  | **192.168.2.1**   | Any              | **8443**    | Any              | **ESTABLISHED, RELATED** | **ACCEPT** |
| 7      | **OUTPUT** | **TCP**  | **192.168.2.1**   | **192.168.3.1**  | Any         | **5432**         | Any                      | **ACCEPT** |
| 8      | **OUTPUT** | Any      | Any               | Any              | Any         | Any              | Any                      | **REJECT** |

__Database__

The Database server is responsible for storing and managing the data.
It runs a PostgreSQL database service (version _17.2_) to manage the connections to the Backend.

It communicates exclusively with the Backend, accepts incoming connections on port `5432`, and only sends responses to requests made by the Backend.

It rejects all other traffic.

| Rule # | Chain      | Protocol | Source          | Destination      | Source Port | Destination Port | State                    | Action     |
|--------|------------|----------|-----------------|------------------|-------------|------------------|--------------------------|------------|
| 1      | **INPUT**  | Any      | 127.0.0.1       | 127.0.0.1        | Any         | Any              | Any                      | **ACCEPT** |
| 2      | **INPUT**  | **TCP**  | **192.168.2.1** | **192.168.3.1**  | Any         | **5432**         | Any                      | **ACCEPT** |
| 3      | **INPUT**  | Any      | Any             | Any              | Any         | Any              | Any                      | **REJECT** |
| 4      | **OUTPUT** | Any      | 127.0.0.1       | 127.0.0.1        | Any         | Any              | Any                      | **ACCEPT** |
| 5      | **OUTPUT** | **TCP**  | **192.168.3.1** | **192.168.2.1**  | Any         | Any              | **ESTABLISHED, RELATED** | **ACCEPT** |
| 6      | **OUTPUT** | Any      | Any             | Any              | Any         | Any              | Any                      | **REJECT** |

#### 2.2.2. Server Communication Security

__Fake Certificate Authority__

A (fake) Certificate Authority (CA) was created to issue the certificate for the Backend server. 
The CA is used to sign the Backend's certificate, which is then used to establish a secure connection between the Backend and the clients.

This setup establishes a ***chain of trust*** (*Client->FakeCA->Backend*, where *A->B* means that *A* trusts *B*), where the clients trust the CA certificate, which in turn trusts the Backend's certificate, thus leading to the clients trusting the Backend.

__Clients and Backend Communication__

The Client and the Backend communicate using HTTPS, which leverages **1-way TLS** to ensure secure and authenticated communication.

The Backend server possesses a certificate (`backend.crt`) signed by the Certificate Authority (`fakeCA.crt`), present in its keystore (`backend.p12`) alongside its private key (`priv.key`).
The Client holds the CA certificate (`fakeCA.crt`) in its own trust store (`truststore-client.jks`) to verify the authenticity of the Backend's certificate, when this is requested of him.

This setup guarantees that the Client is communicating with the legitimate Backend server and that the data exchanged is protected from eavesdropping.

__Backend and Database Communication__

Communication between the Backend and the Database is also secured using HTTPS, however, in this case, it doesn't enforce certificate validation.
The data encryption is ensured by the TLS protocol all the same, but the default PostgreSQL certificate and keys are used, as we consider the communication to be internal to the network and doesn't require the same level of verification as the previous scenario.

<img src="img/db_ssl_files.png" width="600">

__Key/Certificate Distribution__

The initial approach to distributing client public keys involved storing them on the backend server, which would provide the public key to clients upon request. However, this method was deemed insecure because the backend could potentially send a fraudulent public key to the client. This would compromise confidentiality, as the backend could then decrypt messages intended for other clients.

The final approach involved pre-distributing the public keys directly to the clients. In a real-world scenario, public keys could still be distributed via the backend, but additional mechanisms would need to be implemented to allow clients to periodically verify the authenticity of the public keys. This ensures the integrity and trustworthiness of the key distribution process.

The initial distribution of keys and certificates is as follows:

1. **Client**:
    - initially, the client has the CA certificate (`fakeCA.crt` inside the truststore `truststore-client.jks`), its private key (`priv1.key`) and all the clients' public keys (`pub1.key`, `pub2.key`, ...);
    - it then receives the Backend's certificate (`backend.crt`) during the TLS handshake and acquires the public key of the Backend in the process.
2. **Backend**:
    - at the beginning, the Backend has its certificate (`backend.crt`) and its private key (`priv.key`) only (both inside the keystore `backend.p12`).
3. **Database**: the Database doesn't require any certificates or keys to communicate, only the default PostgreSQL certificate and keys are used (`ssl-cert-snakeoil.pem` and `ssl-cert-snakeoil.key`).

### 2.3. Security Challenge

#### 2.3.1. Challenge Overview

The chosen security challenge was group conversations (Security Challenge B).

The introduction of group conversations in MessagIST brought new security challenges, demanding the implementation of additional confidentiality requirements. The primary requirements introduced are as follows:

- **[SRB1: Confidentiality 1]**: Only group members can access the content of messages exchanged within the group. This ensures that non-members are excluded from accessing sensitive information.
- **[SRB2: Confidentiality 2]**: Group members who leave the group must lose access to all future messages. However, their access to messages sent while they were members is preserved.
- **[SRB3: Confidentiality 3]**: System administrators, despite having full access to the database, cannot view the content of the messages exchanged within the group.

The chosen security challenge does not require any changes to the original design, as the mechanism for private messages can be extended to group messages. The main difference is the key distribution, as the group key must be shared with all group members. The main challenge introduced by this security challenge is the introduction and management of group keys ensuring they are distributed exclusively to group members and remain inaccessible to non-members, including backend servers. 

This involves implementing mechanisms for key rotation when group membership changes and maintaining robust encryption to prevent unauthorized access.

#### 2.3.2. Attacker Model

__Fully Trusted__

- **Cryptographic Primitives**: the cryptographic primitives (e.g., AES, RSA, SHA-256) and the libraries implementing them are fully trusted to behave as intended and provide secure encryption, decryption, and signing functionalities.

__Partially Trusted__

- **Clients**: clients are trusted to execute cryptographic operations accurately and safeguard their private keys. This trust assumes that users take reasonable precautions to prevent their private keys from being exposed or compromised. The backend server relies on the client to encrypt messages and manage keys securely but performs the necessary validation of authentication and sequence numbers.

- **Backend**: the backend server is trusted in terms of message routing and user authentication. It securely stores and retrieves encrypted messages and group keys. However, it is not trusted to access the plaintext content of messages or group keys, relying on end-to-end encryption to preserve confidentiality.

- **Database**: the database server is trusted to manage and store data securely, ensuring its availability and consistency. However, it is not trusted with plaintext access to messages or group keys, which are always encrypted before storage.

__Untrusted__

- **System Administrators**: Administrators have full access to the backend database but are considered untrusted with respect to message content. They cannot access the plaintext of any encrypted message or group key.

__Attacker Model__

- **Authentication**: The attacker can authenticate to the system as any user by obtaining their private key. This allows the attacker to impersonate any user and send messages on their behalf. The responsibility for protecting private keys lies with the users.

- **Client-Side Cryptographic Operations**: Cryptographic operations, including message encryption, signature generation, and key management, are performed on the client side. The attacker cannot influence these processes unless they compromise the user’s device or private key.

- **Backend and Database Access**: The attacker cannot directly access the Backend or Database servers due to strict firewall configurations.
Even if the attacker gains access to the servers, they cannot access the content of messages due to encryption and key management mechanisms.

- **Network Communication**: The attacker can eavesdrop on network communication between the client and the backend. However, the communication is encrypted using TLS, preventing the attacker from reading the content of the exchanged messages.

- **Drop Messages**: If the attacker can intercept messages or access the database, he can drop them, preventing the receiver from receiving the message. This is mitigated by implementing message sequence numbers, so that the receiver can detect if a message is missing.

- **Message Manipulation**: The attacker can delete, reorder, or modify messages stored in the backend. However, they cannot generate valid signatures or decrypt message content. The receiver can detect message manipulation by verifying the message signature and integrity.

#### 2.3.3. Solution Design and Implementation

The solution to the group conversation security challenge relies on using group keys. Each group is assigned a rotating symmetric key generated by a group member and sent to backend servers. To ensure confidentiality, the group key is encrypted using the public key of each group member, ensuring that only group members can decrypt the group key to send and receive messages.

The group functionalities include: creating a group, adding a member, removing a member, and sending a group message. The group key is updated upon member addition or removal. The responsibility for generating, encrypting, and distributing the group key lies with the requester of the group operation. 

When a member asks for a member addition or removal, the requester receives a list of current group members in the response. The requester then generates a new symmetric key, encrypts it for each member using their public key, and sends the encrypted key to the backend. The backend updates the group key accordingly.

There is a special case for removing a member from a group. If the requester is the member being removed, the backend only invalidates the group key, preventing the member from accessing future messages. The next member to send a message will generate and distribute a new group key.

When sending a group message, the backend retrieves the group key and the member encrypts the message with it (using a hybrid encryption approach as in private messages). The encrypted message is sent to the backend. To read a message, the backend retrieves the encrypted message and appends the group key of that message to the response. The member then decrypts the message with the group key sent.

This approach ensures that only active group members can access the group key and corresponding messages while guaranteeing that removed members lose access to future messages but retain access to past ones.

## 3. Conclusion

Developing A31 MessagIST involved challenging tasks, such as design solutions to ensure a correct address of the security requirements. The project involved the implementation of secure communication mechanisms, including user registration, login, and message exchange, while ensuring confidentiality, integrity, and authentication.

### 3.1. Analysis of the security requirements satisfaction

- **[SR1: Confidentiality] Only the sender and receiver of a message can see its content.**
This requirement is fully satisfied. Messages are encrypted using the recipient's public key, ensuring that only the intended recipient can decrypt and access the content.
- **[SR2: Integrity 1] The receiver of a message can verify that the sender did wrote the message.**
This requirement is fully satisfied. Messages are signed using the sender's private key, allowing the receiver to verify the message's integrity and authenticity.
- **[SR3: Integrity 2] It must be possible to detect if there is a missing message or if they are out of order**
This requirement is fully satisfied. Messages include a sequence number, allowing the receiver to detect missing or out-of-order messages.
- **[SR4: Authentication] Messages are only send to their authenticated recipients.**
This requirement is fully satisfied. Users must authenticate using their istID and private key to pull the messages.

Security challenge (Group conversations) requirements:

- **[SRB1: Confidentiality 1]: Only group members can access the content of messages exchanged within the group. This ensures that non-members are excluded from accessing sensitive information.**
This requirement is fully satisfied. Group keys are encrypted using the public key of each group member and are rotated when a member is added or removed.
- **[SRB2: Confidentiality 2]: Group members who leave the group must lose access to all future messages. However, their access to messages sent while they were members is preserved.**
This requirement is fully satisfied. When a member is removed from a group, the group key is invalidated or updated, ensuring that the member loses access to future messages. However, the member retains access to past messages since each message has its group key.
- **[SRB3: Confidentiality 3]: System administrators, despite having full access to the database, cannot view the content of the messages exchanged within the group.**
This requirement is fully satisfied. Group keys are encrypted using the public key of each group member, ensuring that only group members can access the group key and corresponding messages.

### 3.2. Possible enhancements in the future

Despite the project's success in meeting the security requirements, there are areas for improvement and future enhancements:

- **Message Retransmission**: The current implementation lacks a retransmission mechanism for dropped messages, which means receivers may miss messages if delivery fails. Since the client can already detect missing messages through sequence numbers, adding functionality to request retransmission of those missing messages would enhance reliability and ensure the successful delivery of all messages.

- **Two-Factor Authentication**: Strengthening user authentication through the addition of two-factor authentication (2FA) would provide an extra layer of security. This approach would require users to provide a second factor, such as a password (using something they know), in addition to their istID and signed challenge(with something they have).

- **Backend and Database Communication Security**: While the system ensures message confidentiality and integrity, the communication between the backend and the database could be further secured. Despite the use of SSL/TLS, implementing mutual TLS (mTLS) would authenticate this communication, ensuring that only trusted backend and database instances can interact.

- **IDS Integration**: Integrating an Intrusion Detection System (IDS) into the Gateway machine would enhance the system's security by monitoring network traffic for suspicious activities or potential attacks. An IDS would provide real-time alerts and notifications of security incidents, enabling rapid response to threats.

### 3.3. Value of the project experience

Developing A31 MessagIST was a valuable experience and the group is proud of the achieved results. The required functionalities were implemented successfully and the security requirements were met. The project provided an opportunity to apply theoretical knowledge to real-world scenarios, enhancing our understanding of secure communication mechanisms and cryptographic protocols.

## 4. Bibliography

[Lecture slides](https://fenix.tecnico.ulisboa.pt/disciplinas/SIRS11/2024-2025/1-semestre/aulas-teoricas)

[Lab guides](https://fenix.tecnico.ulisboa.pt/disciplinas/SIRS11/2024-2025/1-semestre/laboratorios)

[PostgreSQL Documentation - Secure TCP/IP Connections with SSL](https://www.postgresql.org/docs/current/ssl-tcp.html)

[NIST Official Website](https://www.nist.gov/)

[Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/)
