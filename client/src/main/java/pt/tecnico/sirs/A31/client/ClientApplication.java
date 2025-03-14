package pt.tecnico.sirs.A31.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

@SpringBootApplication
public class ClientApplication {

    private final String configPath = "resources/configFile.txt";

    @Value("${backend.domain}")
    private String serverDomain;

    @Value("${backend.port}")
    private String serverPort;

	public static void main(String[] args) {
		SpringApplication.run(ClientApplication.class, args);
	}

    @Bean
    public RestClient restClient() {
        if (serverDomain == null || serverPort == null) {
            throw new IllegalArgumentException("Client domain and port must be defined in application.properties");
        }
        System.out.println("Connecting to server at " + serverDomain + ":" + serverPort);
        return RestClient.builder()
            .baseUrl(serverDomain + ":" + serverPort)
            .build();
    }

    @Bean
    public MessagingService messagingService(RestClient restClient) {
        return new MessagingService(restClient);
    }

    @Bean
    public Client client(MessagingService messageService) {
        return new Client(messageService, configPath);
    }

    @Bean
    public CommandLineRunner run(MessagingService messagingService, Client client) {
        return args -> {
            Scanner scanner = new Scanner(System.in);
            boolean running = true;

            while (running) {
                System.out.println("\nAvailable commands:");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Send Message");
                System.out.println("4. Pull Messages");
                System.out.println("5. Create Group");
                System.out.println("6. Add Member to Group");
                System.out.println("7. Remove Member from Group");
                System.out.println("8. Send Message to Group");
                System.out.println("0. Exit");
                System.out.print("\nEnter command number: ");

                String input = scanner.nextLine();

                try {
                    switch (input) {
                        case "1":
                            System.out.print("Enter username: ");
                            String registerUsername = scanner.nextLine();
                            client.register(registerUsername);
                            break;

                        case "2":
                            System.out.print("Enter username: ");
                            String username = scanner.nextLine();
                            client.login(username);
                            break;

                        case "3":
                            System.out.print("Enter recipient username: ");
                            String recipient = scanner.nextLine();
                            System.out.print("Enter message content: ");
                            String content = scanner.nextLine();
                            client.sendMessage(recipient, content);
                            break;

                        case "4":
                            client.pullMessages();
                            break;

                        case "5":
                            System.out.print("Enter group name: ");
                            String createGroupName = scanner.nextLine();
                            List<String> members = new ArrayList<>();
                            System.out.print("Enter number of members: ");
                            int numMembers = Integer.parseInt(scanner.nextLine());
                            for (int i = 0; i < numMembers; i++) {
                                System.out.print("Enter member " + (i + 1) + ": ");
                                String member = scanner.nextLine();
                                members.add(member);
                            }
                            client.createGroup(createGroupName, members);
                            break;

                        case "6":
                            System.out.print("Enter group name: ");
                            String addGroupName = scanner.nextLine();
                            System.out.print("Enter username to add: ");
                            String userToAdd = scanner.nextLine();
                            client.addMemberToGroup(addGroupName, userToAdd);
                        break;

                        case "7":
                            System.out.print("Enter group name: ");
                            String removeGroupName = scanner.nextLine();
                            System.out.print("Enter username to remove: ");
                            String userToRemove = scanner.nextLine();
                            client.removeMemberFromGroup(removeGroupName, userToRemove);
                            break;

                        case "8":
                            System.out.print("Enter group name: ");
                            String groupName = scanner.nextLine();
                            System.out.print("Enter message content: ");
                            String groupContent = scanner.nextLine();
                            client.sendMessageGroup(groupName, groupContent);
                            break;

                        case "0":
                            running = false;
                            System.out.println("Exiting...");
                            break;

                        default:
                            System.out.println("Invalid command!");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
            scanner.close();
            System.exit(0);
        };
    }
}