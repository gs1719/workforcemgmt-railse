# Workforce Management - Starter Project





This is a Spring Boot application for the Backend Engineer take-home assignment.





## How to Run





1.  Ensure you have Java 17 and Gradle installed.

2.  Open the project in your favorite IDE (IntelliJ, VSCode, etc.).

3.  Run the main class `com.railse.hiring.workforcemgmt.Application`.

4.  The application will start on `http://localhost:8080`.





## API Endpoints





Here are some example `cURL` commands to interact with the API.





### Get a single task

```bash

curl --location 'http://localhost:8080/task-mgmt/1'

```





### Create a new task

```bash

curl --location 'http://localhost:8080/task-mgmt/create' \\

--header 'Content-Type: application/json' \\

--data '{

&nbsp;  "requests": \[

&nbsp;      {

&nbsp;          "reference\_id": 105,

&nbsp;          "reference\_type": "ORDER",

&nbsp;          "task": "CREATE\_INVOICE",

&nbsp;          "assignee\_id": 1,

&nbsp;          "priority": "HIGH",

&nbsp;          "task\_deadline\_time": 1728192000000

&nbsp;      }

&nbsp;  ]

}'

```





### Update a task's status

```bash

curl --location 'http://localhost:8080/task-mgmt/update' \\

--header 'Content-Type: application/json' \\

--data '{

&nbsp;  "requests": \[

&nbsp;      {

&nbsp;          "task\_id": 1,

&nbsp;          "task\_status": "STARTED",

&nbsp;          "description": "Work has been started on this invoice."

&nbsp;      }

&nbsp;  ]

}'

```





### Assign tasks by reference (Bug #1 is here)

This assigns all tasks for `reference\_id: 201` to `assignee\_id: 5`.

```bash

curl --location 'http://localhost:8080/task-mgmt/assign-by-ref' \\

--header 'Content-Type: application/json' \\

--data '{

&nbsp;  "reference\_id": 201,

&nbsp;  "reference\_type": "ENTITY",

&nbsp;  "assignee\_id": 5

}'

```





### Fetch tasks by date (Bug #2 is here)

This fetches tasks for assignees 1 and 2. It incorrectly includes cancelled tasks.

```bash

curl --location 'http://localhost:8080/task-mgmt/fetch-by-date/v2' \\

--header 'Content-Type: application/json' \\

--data '{

&nbsp;  "start\_date": 1672531200000,

&nbsp;  "end\_date": 1735689599000,

&nbsp;  "assignee\_ids": \[1, 2]

}'

```



