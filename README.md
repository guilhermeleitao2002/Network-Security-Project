# A31 MessagIST Project Read Me

<!-- this is an instruction line; after you follow the instruction, delete the corresponding line. Do the same for all instruction lines! -->

## Team

| Number | Name             | User                                     | E-mail                                          |
|--------|------------------|------------------------------------------|-------------------------------------------------|
| 99189  | Carolina Coelho  | <https://github.com/carolcoelho11>       | <mailto:carolina.coelho@tecnico.ulisboa.pt>     |
| 99951  | Guilherme Leitão | <https://github.com/guilhermeleitao2002> | <mailto:guilhermeleitao0202@tecnico.ulisboa.pt> |
| 99335  | Tiago Silva      | <https://github.com/trvds>               | <mailto:tiagovsilva@tecnico.ulisboa.pt>         |

![Carolina](img/carolina.png) ![Guilherme](img/guilherme.png) ![Tiago](img/tiago.png)

## Contents

This repository contains documentation and source code for the *Network and Computer Security (SIRS)* project.

The [REPORT](REPORT.md) document provides a detailed overview of the key technical decisions and various components of the implemented project.
It offers insights into the rationale behind these choices, the project's architecture, and the impact of these decisions on the overall functionality and performance of the system.

This document presents installation and demonstration instructions.

## Installation

To see the project in action, it is necessary to setup a virtual environment, with 3 networks and 6 machines (3 of which are clients).

The following diagram shows the networks and machines:

![Diagram](img/diagram.png)

### Prerequisites

All the virtual machines are based on: Linux 64-bit, Kali 2024.3

[Download](https://cdimage.kali.org/kali-2024.3/kali-linux-2024.3-virtualbox-amd64.7z) and [install](https://www.kali.org/docs/virtualization/install-virtualbox-guest-vm/) a virtual machine of Kali Linux 2024.3.  

Log in to the machine (username: kali, password: kali), open a terminal and run the [initialization script](config/initial.sh) to install all the necessary packages.
    
```sh
./initial.sh
```

**Note**: you need to have the correct ssh keys to be able to access the [repository](https://github.com/tecnico-sec/A31-MessagIST), so follow these guides to [generate](https://docs.github.com/en/authentication/connecting-to-github-with-ssh/generating-a-new-ssh-key-and-adding-it-to-the-ssh-agent) and [add](https://docs.github.com/en/authentication/connecting-to-github-with-ssh/adding-a-new-ssh-key-to-your-github-account) them to your github account.

Now that you have all the common configurations set up, you can proceed to cloning the VM into the necessaries machines:

1. Close the VM and open the VirtualBox home screen;
2. Right-click on the original VM and select *Clone...*;
3. Name it "Client 1", select *Generate new MAC addresses for all network adapters* and click *Next*;
4. Select *Linked clone* and click *Finish*;
5. Repeat steps *2* through *4* for the following names: "Client 2", "Client 3", "Gateway", "Backend", "Database".

Now that you have all the machines cloned, you can add the required adapters to each machine:

- **Client 1**:
    - Go to *Settings* -> *Network (Expert)* -> ***Adapter 1***;
    - Make sure *Enable Network Adapter* is checked;
    - Select *Attached to: Internal Network* and *Name: **sw-clients***;
    - Select *Promiscuous Mode: Allow VMs*;
    - Click *OK*.
- **Client 2**:
    *Repeat the same steps.*
- **Client 3**:
    *Repeat the same steps.*
- **Gateway**:
    - Go to *Settings* -> *Network (Expert)* -> ***Adapter 1***;
    - Make sure *Enable Network Adapter* is checked;
    - Select *Attached to: Internal Network* and *Name: **sw-clients***;
    - Select *Promiscuous Mode: Allow VMs*;
    - Click *OK*;
    - Go to ***Adapter 2***;
    - Make sure *Enable Network Adapter* is checked;
    - Select *Attached to: Internal Network* and *Name: **sw-backend***;
    - Select *Promiscuous Mode: Allow VMs*;
    - Click *OK*;
    - Go to ***Adapter 3***;
    - Make sure *Enable Network Adapter* is checked;
    - Select *Attached to: Internal Network* and *Name: **sw-db***;
    - Select *Promiscuous Mode: Allow VMs*;
    - Click *OK*;
- **Backend**:
    - Go to *Settings* -> *Network (Expert)* -> ***Adapter 1***;
    - Make sure *Enable Network Adapter* is checked;
    - Select *Attached to: Internal Network* and *Name: **sw-backend***;
    - Select *Promiscuous Mode: Allow VMs*;
    - Click *OK*.
- **Database**:
    - Go to *Settings* -> *Network (Expert)* -> ***Adapter 1***;
    - Make sure *Enable Network Adapter* is checked;
    - Select *Attached to: Internal Network* and *Name: **sw-db***;
    - Select *Promiscuous Mode: Allow VMs*;
    - Click *OK*.

### Machine configurations

For each machine, there is an initialization script with the machine name, with prefix `init-` and suffix `.sh` that installs all the necessary packages and makes all required configurations in the clean machine. There is also a *firewall* script that configures the firewall rules for each machine with the respective name, with prefix `firewall-` and suffix `.sh`.

To test if the configuration changes took place correctly, you can run the following command and check if the IP addresses correspond to the correct network interfaces:

```sh
sudo ifconfig
```

If you wish to test if the firewall is working correctly, try pinging all the machines from everywhere before running the firewall script. After running the firewall script, try pinging the machines again and see if the firewall is blocking the pings accordingly.

Next we have custom instructions for each machine.

#### **Client 1**

This machine runs the client application.

Log in to the machine, open a terminal and run the respective client [configuration script](config/init-client1.sh).

```sh
sudo ./config/init-client1.sh
```

The machine will reboot to apply the changes.

#### **Client 2**

*Repeat the same steps above but with the appropriate [configuration](config/init-client2.sh) script.*

#### **Client 3**

*Repeat the same steps above but with the appropriate [configuration](config/init-client3.sh) script.*

#### **Gateway**

This machine runs the gateway.

Log in to the machine, open a terminal and run the [gateway configuration script](config/init-gateway.sh).

```sh
sudo ./config/init-gateway.sh
```

The machine will reboot to apply the changes. Next, run the firewall script:

```sh
sudo ./firewall/firewall-gateway.sh
```

#### **Backend**

This machine runs the backend logic.

Log in to the machine, open a terminal and run the [backend configuration script](config/init-backend.sh).

```sh
sudo ./config/init-backend.sh
```

The machine will reboot to apply the changes. Next, run the firewall script:

```sh
sudo ./firewall/firewall-backend.sh
```

#### **Database**

This machine runs the database application (PostgreSQL v17.2).

Log in to the machine, open a terminal and run the [database configuration script](config/init-database.sh).

```sh
sudo ./config/init-database.sh
```

The machine will reboot to apply the changes. Next, run the firewall script:

```sh
sudo ./firewall/firewall-database.sh
```

## Demonstration

Now that all the networks and machines are up and running, ...

Before running each client, you have to manually register the intended usernames in the [configuration file](client/resources/configFile.txt) of the client application.
For security reasons, the only private key provided in the configuration file should be the one used by the respective client.
Presently, the file already contains an example of a configuration for three clients (you ought to remove the privates keys yourself).

It's worthy to mention that, on startup, the application creates a file (`message_sequences.csv`) that holds the sequence of messages sent by that respective client.

### Running the Backend

To run the backend, open a terminal and run the following command:

```sh
cd backend/ && mvn spring-boot:run
```

### Running the Client

To run the client, open a terminal and run the following command:

```sh
cd client/ && mvn spring-boot:run
```

### Security Mechanisms

1. Below is an example of the same message being sent with and without TLS from the perspective of a potential attacker sniffing the network:

    - **Without TLS**:

    <img src="img/noTLS_wireshark.png" width="600" height="470" />
    <img src="img/noTLS_stream.png" width="600" />

    - **With TLS**:

    <img src="img/wTLS_wireshark.png" width="600" height="470" />
    <img src="img/wTLS_stream.png" width="600" />

2. Here is displayed what happens when a clients sends a message with the wrong sequence number:

    <img src="img/wrong_sequence.png" width="600" />

3. The following image shows what happens when the backend sends a response message to the client with the wrong nonce:

    <img src="img/wrong_nonce.png" width="600" />

This concludes the demonstration.

## Additional Information

### Video Link

The video demonstration of the project's functionality can be found [here](https://www.youtube.com/watch?v=ppORTQEElzA).

### Links to Used Tools and Libraries

- [Java 17](https://openjdk.java.net/)
- [Maven 3.8.1](https://maven.apache.org/)
- [Spring-Boot 3.4.0](https://spring.io/projects/spring-boot)
- [Postgres 17.2](https://www.postgresql.org/)

### License

This project is licensed under the MIT License - see the [LICENSE.txt](LICENSE.txt) for details.
