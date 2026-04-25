package main.command;

import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Interface representing a command that can be executed.
 * All command classes should implement this interface to provide
 * their specific execution logic.
 */
public interface Command {
    /**
     * Executes the command and returns the result as an ObjectNode.
     *
     * @return ObjectNode containing the execution result
     */
    ObjectNode execute();
}
