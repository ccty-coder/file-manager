# File Management Service

A Spring Boot 3.x REST API for file management operations including upload, download, delete, list, directory traversal, and search functionality.

## Requirements

- Java 17
- Maven 3.x

## Project Structure

```
file-manager/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── filemanager/
│   │   │           ├── FileController.java
│   │   │           ├── FileService.java
│   │   │           ├── FileManagementApplication.java
│   │   │           ├── exception/
│   │   │           │   ├── GlobalExceptionHandler.java
│   │   │           │   ├── FileOperationException.java
│   │   │           │   └── ErrorResponse.java
│   │   │           └── model/
│   │   │               ├── DirectoryNode.java
│   │   │               ├── FileMetadata.java
│   │   │               └── SearchRequest.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
│           └── com/
│               └── filemanager/
│                   ├── FileControllerTest.java
│                   └── FileServiceTest.java
```

## API Endpoints

### Upload File
**POST** `/api/files/upload`
- Parameters:
  - `path`: Destination path for the file
  - `file`: MultipartFile to upload
- Returns: FileMetadata

### Download File
**GET** `/api/files/download`
- Parameters:
  - `path`: Path to the file to download
- Returns: File content as octet-stream

### Delete File
**DELETE** `/api/files/delete`
- Parameters:
  - `path`: Path to the file/directory to delete
- Returns: 204 No Content

### List Files
**GET** `/api/files/list`
- Parameters:
  - `path`: Directory path to list (default: ".")
- Returns: List<FileMetadata>

### Traverse Directory
**GET** `/api/files/traverse`
- Parameters:
  - `path`: Directory path to traverse (default: ".")
  - `depth`: Maximum traversal depth (default: 5)
- Returns: DirectoryNode (tree structure)

### Search Files
**POST** `/api/files/search`
- Body (JSON):
  ```json
  {
    "path": ".",
    "fileName": "search-term",
    "recursive": true
  }
  ```
- Returns: List<FileMetadata> of matching files

### Create Directory
**POST** `/api/files/directory/create`
- Parameters:
  - `path`: Directory path to create
- Returns: 201 Created

## Running the Application

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The service will start on `http://localhost:8080`

## Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=FileServiceTest
mvn test -Dtest=FileControllerTest
```

## Configuration

Edit `src/main/resources/application.yml` to configure:

- Server port
- Max file upload size
- Base storage path
- Logging levels

## Default Configuration
- Server port: 8080
- Max file size: 10MB
- Storage path: `./storage`
