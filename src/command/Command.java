
package command;


public interface Command {

    CommandResult execute();
    CommandResult undo();
    String getDescription();
}
