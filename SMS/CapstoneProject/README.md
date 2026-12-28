# Student Management System

Needs JDK 25 (LTS), Maven, MySQL on port 3306, Node.js 20+.

## Run (CMD)

    cd backend
    mvn clean package

Open six terminals in the backend folder, one each for student, faculty, course, auth, attendance, result:

    set DB_PASSWORD=your_mysql_password
    cd student-service
    mvn spring-boot:run

Seventh terminal:

    cd frontend
    npm install
    npm run dev

Open http://localhost:5173

## Test order
1. Admin (admin@sms.com / Admin@123): add department, faculty, course.
2. Register a student. Admin sets roll number, departmentId, semester.
3. Student enrolls.
4. Faculty logs in, selects the course, marks attendance and marks.
5. Student views attendance, results and report.

Databases are created automatically.
