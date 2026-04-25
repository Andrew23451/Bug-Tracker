# Theme 2 OOP - Bug Tracker Pro

## Package and Class Organization

### Model
The `model` package contains the main entities of the system, logically grouped to ensure a clear separation of responsibilities. It is structured as follows:

* **comment** — manages comments left by users within tickets.
* **enums** — stores constant data types (e.g.: ticket status, priority).
* **history** — classes dedicated to tracking changes made to entities.
* **milestone** — defines the objectives and major stages of the project.
* **notification** — the alert and messaging system for users.
* **ticket** — the core of the system, defining the attributes and logic of a bug/task.
* **user** — manages users and their roles.

### File IO & Input Parsing
The `fileio` package handles the transformation of JSON files into Java objects. Input parsing is managed separately for each ticket type, with a class to form the command list and a loader. We used the Jackson Library to handle input dynamically:

* **ParamsInput** (Abstract Class) — represents the base for all ticket parameters. Through the `@JsonTypeInfo` and `@JsonSubTypes` annotations, the system decides at runtime whether to create a `BugParamsInput`, `FeatureParamsInput` or `UiFeedbackInput` object.
* **CommandInput** — encapsulates an entire command to be executed.
* **InputLoader** - the entry point that reads input files and instantiates the command list.

### Command
The `command` package isolates the execution logic of user actions from the rest of the system. It is organized by category, as follows:

* **flow** - manages the beginning of an application testing period.
* **milestone/notification/ticket** - sub-packages containing specific implementations for actions targeting these classes.
* **report** - generation of statistics and activity reports (metrics).
* **search** - the logic for searching and filtering tickets and developers.
* **CommandInvoker** - the class that coordinates the execution of all commands.

### Repository
The `repository` package stores important data in memory. Since many commands do not display output directly, it is necessary to retain those operations in databases:

* **MilestoneRepository** - manages the storage of project milestones.
* **TicketRepository** - the central database for all reported tickets.
* **UserRepository** - keeps track of users in the system (they are limited).
* **NotificationRepository** - manages the notification queue and keeps track of which user should receive them subsequently.

### Service
The `service` package is where the **BusinessLogic** resides. It coordinates the interaction between repositories to execute fairly complex rules:

* **MilestoneService** - implements calculation algorithms for milestone progress. For example, it manages the automatic unlocking of milestones and the increase in ticket priority as the deadline approaches.
* **DeveloperService/SearchService** - provides specific functionalities for performance calculation or advanced filtering.

### Constants
The `constants` package aims to store specific constants for each ticket type or seniority level, helping to eliminate the concept of **magic numbers**, while also separating these constants from the logic of calculating performance/reports.

### Interaction Between Packages
The interaction is fairly simple and logical: it starts with input parsing, and `command` receives these objects, subsequently calling methods from `service` to execute the entire logic. These services query and update the system state through `repositories`, which manipulate the classes from `model`.

## Design Patterns

1. **Builder**

* We implemented the `Builder` pattern to manage the complexity of creating `Ticket` objects, which contain numerous optional fields such as *assignedTo* and *errorCode*. We used a static inner class, which allows encapsulating the construction process directly inside the class it creates.

2. **Factory**

* We implemented the `TicketFactory` class to abstract the process of creating objects from the `Ticket` hierarchy. The benefits were that the decision logic is isolated in a single place, eliminating code duplication and also respecting the Open/Closed principle. If a new ticket type is needed, the only required modification will be in this class.

3. **Command**

* We implemented a `Command Pattern` to encapsulate each user action into a separate object that implements a common `Command` interface. The interface defines a standard `execute()` method. The role of the `invoker` was to decouple the JSON input from the object that knows how to execute it. It receives a `CommandInput` as a parameter, identifies the action type and delegates execution to the specific class (e.g.: `AddCommentCommand`). The OOP Single Responsibility Principle is respected.

4. **Visitor**

* We used `Visitor` to implement a flexible filtering system, capable of processing different entities without adding additional logic to `Ticket` or `Developer`. The `SearchFilterVisitor` interface defines the contract for *visiting* each entity type. This allows the implementation of various filters (e.g.: `BusinessPriorityFilter`, `KeywordsFilter`, `SeniorityFilter`). The `SearchFilterVisitable` interface, implemented by the filtering classes, allows *accepting* a *visitor*, realizing the **Double Dispatch** mechanism. The Open/Closed principle is respected, allowing additional filters to be added without affecting the `Ticket` or `Developer` classes.

5. **Observer**

* We implemented the `Observer` pattern to manage the real-time notification system, ensuring communication between actions and users. The `MilestoneObserver` interface defines the events for which notifications should be sent. `MilestoneSubject` is a base class that maintains the list of observers and provides notification methods. The `Milestone` class extends this subject, becoming the source of events. `NotificationService` implements the observer interface and reacts to events by generating and storing notifications in `NotificationRepository`.

6. **Singleton**

* We implemented the `Singleton` pattern for the `PerformanceScoreRegistry` class to centrally manage the calculated performance scores of users. By using a `Private` constructor and the static `getInstance()` method, it is guaranteed that only one instance of the registry exists throughout the entire code. The `SearchCommand` class uses this registry to enrich developer search results with their current scores. If the `GeneratePerformanceReport` command is applied, the score is updated and reflected in the output of the search command.

## Application of All Learned Concepts

For this assignment we wanted to apply as many concepts learned throughout the semester as possible:

### **Functional Programming**

We used functional programming with the help of `stream()`, helper methods (filter, map, toList(), etc.) and lambda expressions, making it very easy to iterate through list elements and apply what is needed.

### **Generics**

In the `Ticket` class hierarchy we used `Generics` in the form of `Builder<T extends Builder<T>>`. If Ticket.Builder were not generic, a method such as `description(String desc)` would always return Ticket.Builder. In practice, it allows methods defined in the parent class to return the exact type of the child class, thus avoiding the loss of specific methods through *upcasting* to the abstract class.

### **Exceptions**

Within the `SearchService` class we used multiple `try` and `catch` blocks to ensure that a field from the `search` command that does not exist would not alter the desired output. Since a filter may or may not appear, this safety measure was taken to ensure that if a filter does not exist, a `NullPointerException` is not thrown.