# Wipro TalentNext – Student Management REST API

A beginner-friendly Spring Boot REST API lab that implements CRUD operations for students.

## Requirements

- JDK 17
- Eclipse IDE (with Maven support)
- Internet connection for the first Maven dependency download
- Postman

## Import into Eclipse

1. Extract the ZIP file.
2. Open Eclipse.
3. Choose **File → Import → Maven → Existing Maven Projects**.
4. Browse to the extracted `Wipro_TalentNext_Student_Management` folder.
5. Select the `pom.xml` project and click **Finish**.
6. Wait for Maven to download dependencies. If needed, right-click the project → **Maven → Update Project**.
7. In Project Explorer, open `src/main/java` → `com.example.studentmanagement`.
8. Right-click `DemoApplication.java` → **Run As → Java Application** (or Spring Boot App if available).
9. Wait for the console message indicating the application started on port 8080.

## REST API endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Purpose | Success response |
|---|---|---|---|
| GET | `/students` | Get all students | 200 OK |
| GET | `/students/{id}` | Get one student | 200 OK; 404 if missing |
| POST | `/students` | Add a student | 201 Created; 409 if ID exists |
| PUT | `/students/{id}` | Update a student | 200 OK; 404 if missing |
| DELETE | `/students/{id}` | Delete a student | 204 No Content; 404 if missing |

## Test using Postman

### 1. Add a student
- Method: POST
- URL: `http://localhost:8080/students`
- Body → raw → JSON
```json
{
  "studentId": 1,
  "studentName": "Aarav Kumar",
  "department": "Computer Science",
  "email": "aarav@example.com",
  "marks": 88.5
}
```
Expected: `201 Created` and the student object in the response.

### 2. Get all students
- Method: GET
- URL: `http://localhost:8080/students`
Expected: `200 OK` and a JSON array.

### 3. Get one student
- Method: GET
- URL: `http://localhost:8080/students/1`
Expected: `200 OK` and the student object.

### 4. Update a student
- Method: PUT
- URL: `http://localhost:8080/students/1`
- Body → raw → JSON
```json
{
  "studentName": "Aarav Kumar",
  "department": "Information Technology",
  "email": "aarav.kumar@example.com",
  "marks": 92
}
```
Expected: `200 OK`. The ID in the URL is retained.

### 5. Delete a student
- Method: DELETE
- URL: `http://localhost:8080/students/1`
Expected: `204 No Content`.

### 6. Verify deletion
- Method: GET
- URL: `http://localhost:8080/students/1`
Expected: `404 Not Found`.

## Postman collection

Import `postman/Student_Management_API.postman_collection.json` into Postman. Run the requests in order. The POST request creates the sample student used by the other requests.

## Project structure

```text
Wipro_TalentNext_Student_Management/
├── pom.xml
├── README.md
├── postman/
│   └── Student_Management_API.postman_collection.json
└── src/
    └── main/
        ├── java/com/example/studentmanagement/
        │   ├── DemoApplication.java
        │   ├── controller/StudentController.java
        │   └── model/Student.java
        └── resources/application.properties
```

## Notes

- This exercise uses an in-memory `ArrayList` to keep the focus on REST fundamentals and CRUD operations. Data is cleared when the application stops.
- No database is required for this lab.
- The project uses Java 17 and Spring Boot 3.5.9.
- For submission, push the extracted project to your own GitHub repository and submit that repository URL if your trainer/platform asks for a repository link. Also include Postman screenshots if evidence is requested.
"# WTN_Day1_Task" 
