# school-api

Spring Boot + Spring Data JPA: OneToOne, OneToMany, ManyToMany (@JoinTable və 3-cü entity ilə).

## İşə salmaq

```
docker compose up -d
./gradlew bootRun
```

Əsas URL: `http://localhost:8081/test-demo`

## Endpoint-lər

### Users
- POST `/api/users`
- GET `/api/users/{id}`
- GET `/api/users/by-email?email=...`
- GET `/api/users?gender=MALE`
- GET `/api/users/without-passport`
- PUT `/api/users/{id}`
- DELETE `/api/users/{id}`
- POST `/api/users/{id}/passport`
- GET `/api/users/{id}/passport`
- DELETE `/api/users/{id}/passport`

### Departments
- POST `/api/departments`
- GET `/api/departments`
- GET `/api/departments/{id}`
- GET `/api/departments/without-employees`
- PUT `/api/departments/{id}`
- DELETE `/api/departments/{id}`

### Employees
- POST `/api/employees`
- GET `/api/employees/{id}`
- GET `/api/employees/department/{departmentId}`
- GET `/api/employees/salaryrange?min=500&max=2000`
- GET `/api/employees/department/{id}/averagesalary`
- PUT `/api/employees/{id}`
- DELETE `/api/employees/{id}`

### Students
- POST `/api/students`
- GET `/api/students`
- GET `/api/students/{id}`
- GET `/api/students/without-courses`
- PUT `/api/students/{id}`
- DELETE `/api/students/{id}`
- POST `/api/students/{studentId}/courses/{courseId}`
- DELETE `/api/students/{studentId}/courses/{courseId}`

### Courses
- POST `/api/courses`
- GET `/api/courses`
- GET `/api/courses/{id}`
- GET `/api/courses/student/{studentId}`
- GET `/api/courses/{id}/students`
- GET `/api/courses/{id}/students/count`
- PUT `/api/courses/{id}`
- DELETE `/api/courses/{id}`

### Authors
- POST `/api/authors`
- GET `/api/authors?country=Azerbaijan`
- GET `/api/authors/{id}`
- GET `/api/authors/without-books`
- GET `/api/authors/{id}/books`
- PUT `/api/authors/{id}`
- DELETE `/api/authors/{id}`

### Books
- POST `/api/books`
- GET `/api/books?title=java`
- GET `/api/books/{id}`
- GET `/api/books/cheaper-than?price=20`
- PUT `/api/books/{id}`
- DELETE `/api/books/{id}`
- POST `/api/books/{bookId}/authors/{authorId}`
- DELETE `/api/books/{bookId}/authors/{authorId}`