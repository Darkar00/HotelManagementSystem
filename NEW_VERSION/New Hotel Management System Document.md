# New Hotel Management System Development Document

This document will serve as a record of this project's development. It will contain the initial plan, requirements, design, test records, final conclusion, and the rationale behind it all. I wanted this project to review some of the material I learned previously, while also learning a couple new things to challenge myself.

## Starting Plan

Before even touching an IDE and beginning to code, I knew having a plan was going to be the most important part of this project. Once I knew what I wanted for certain, and why, then I could start the design. After the designing, then pieces would begin to fall into place. I also knew that, once I was completed with this project, I would be moving onto other projects. In other words, I would do little to actively maintain this project after completion. This reasoning led me to adopt a waterfall methodology for the project. This would not be absolute for the entire project (after all, how many projects go perfectly according to plan?) and I was willing to adjust as needed.

That said, this was my initial plan for development:

1. Definition: Define the project goals and and scope.

2. Requirements: Establish a set of user and system requirements from the project goals and scope.

3. Research: Determine the best tools for the project (programming languages, database types, testing tools, etc.) based on the system requirements.

4. Design: Design the system structural and behavioral diagrams using architectural and design patterns, as well as system requirements.

5. Development: Implement the system code based on the previous system structural and behavioral diagrams.

6. Testing: Test and revise the system implementation based on the system requirements.
   
   (**Note: Development and Testing may be done somewhat in parallel, since smaller units of code will need to be tested before being integrated into larger sections.**)

7. Conclusion: Possibly attempt deployment of the system, and conclude with a reflections of the results of the project.

Finally, while waterfall methodology generally does not allow changes to plans, I was willing to adapt and shift the plan as needed. 

## Definition

This project is to create a system for managing hotels. Managers should be able to make a virtual representation of their hotels and manage them. 

**Hotel representations should have:**

* a location (where the hotel is physically located)

* rooms (which can vary by different details such as price, availability, etc. and can be managed as necessary)

* services (which can be provided to guests and managed)

* employees (who provide the services and complete various tasks around the hotel)

* guests (who make reservations of rooms in the hotel and use services)

* reservations (a room or collection of rooms reserved by guests)

This is not an exhaustive list of the features representations can have, and more features can be added to support these main features. 

**There are three main types of people who might use this system:**

* Managers: The people managing the hotel. They have the most control over the hotel representations, and can change these representations as they wish.

* Employees: The people working at the hotel, added by the managers. They have limited control over the hotel representations to the extent given by their managers to assist in running the hotel. This may be making/cancelling reservations for guests or completing tasks assigned by the managers.

* Guests: The people staying at the hotel. They have no control over the hotel representations. Rather, they can use the system to make reservations and request/use services provided to them.  

Note: each type can be further divided into their own subtypes as needed, such as different kinds of employees or levels of management.

**Each type would have their own subsystem they would be able to use, which would function almost idependently of each other.** This ensures that, for example, a guest cannot assume the role of manager. 

**Each subsystem should have a website portion for the user, a control portion that responds to the user** (should not be on the user's system, for the sake of security) **and manages requests/logic, and a database portion that handles information stored/changed in the database element of the system**. 

**Regarding the database element of the system, for the sake of simplicity and my own sanity, there will be one database.** Some parts of it should be accessible by multiple subsystems (such as room information, reservations, etc) while other parts of it should be restricted to specific subsystems (such as login information).

## Requirements

For requirements I will take inspiration from a previous project in two key ways. First, I wanted to divide the requirements into categories to make them easier to keep track of. Secondly, I decided to keep the requirements in a card-like structure to make them as painless to make, document, change, and keep track of.

Requirements will be kept in two distinct categories, user requirements and system requirements. User requirements are made first, and are more general and "layman" requirements about the system that are easier to understand. System requirements are made by taking the user requirements and refining them into more specific requirements that can be fulfilled technically in the system. One user requirement can be refined into the multiple system requirements, since a demand could take many small parts within a system to fulfill.

Additionally, I wanted to implement two more categories that the requirements of both of the previous categories would fall into, namely functional requirements and non-functional requirements (so requirements overall would be functional user requirements, functional system requirements, non-functional user requirements, and so forth). Functional requirements distinguish what requirements MUST be fulfilled for the system to function on a basic level. Non-functional requirements address other aspects of the system that are not purely functional, but are as important (such as UI, loading times, constraints on the system from external sources, etc).

Regarding the requirement cards, I my plan is to make a separate section of the requirement cards in the back of this document, while I summarize said requirement cards here in this section. That way, while I work on the rest of the document and constantly have to change these cards, I will have to scroll down past sections I have not done yet, rather than scroll up past sections that I have long done with mountains of paragraphs and diagrams. I have also done this in the interest of the readers of this document as well, both to give them a reliable place to refer back to the cards to, and to give those who are not interested in the technical specs of all the requirements to get the gist and move on.

For the 

## Research

## Design

## Development

## Testing

## Conclusion

## Requirement Cards

## Glossary
