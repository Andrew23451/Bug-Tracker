package main.command.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.repository.UserRepository;
import main.service.NotificationService;
import java.util.List;

public final class ViewNotificationsCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ViewNotificationsCommand(final CommandInput commandInput,
                                    final UserRepository userRepository,
                                    final NotificationService notificationService) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        String username = commandInput.getUsername();

        output.put("command", "viewNotifications");
        output.put("username", username);
        output.put("timestamp", commandInput.getTimestamp());

        if (!userRepository.exists(username)) {
            output.put("error", "The user " + username + " does not exist");
            return output;
        }

        List<String> notifications = notificationService.getUserNotifications(username);
        ArrayNode notificationsArray = mapper.createArrayNode();
        notifications.forEach(notificationsArray::add);
        output.set("notifications", notificationsArray);

        notificationService.clearUserNotifications(username);

        return output;
    }
}
