# Work Schedule Service

## Project Description

Work Schedule Service is a REST microservice for managing production work schedules. The service provides REST API endpoints for creating, reading, updating, and deleting work schedules. It also includes automated Excel file processing capabilities for bulk schedule imports.

## Technology Stack

- **Java**: 17
- **Spring Boot**: 3.4.0
- **Build Tool**: Maven
- **Database**: MySQL
- **Excel Processing**: Apache POI 5.2.5
- **Testing**: JUnit 5, Mockito, Spring Test

## Application Architecture

This is a REST microservice that:
- Exposes REST API endpoints for work schedule management
- Processes Excel files automatically from a watch directory
- Implements upsert logic (update if exists, create if new) based on production order and shift
- Archives processed files and handles errors gracefully
- Integrates with ControlCards application via Feign Client

## Core Features

### REST API Endpoints
- **GET** `/api/schedules` - Retrieve schedules with optional filters (date, shift, work center)
- **GET** `/api/schedules/{id}` - Get schedule by ID
- **POST** `/api/schedules` - Create new schedule
- **PUT** `/api/schedules/{id}` - Update existing schedule
- **DELETE** `/api/schedules/{id}` - Delete schedule

### Automated File Processing
- Monitors `work-schedules/incoming` directory for Excel files
- Processes files automatically using scheduled job
- Implements upsert logic: updates existing schedules or creates new ones
- Moves processed files to archive directory
- Handles errors and moves failed files to error directory
- Publishes Spring Events for file processing status

### Scheduling
- **Cron-based**: File processing scheduler (checks for new files periodically)
- **Fixed delay**: File cleanup scheduler (removes old archived files)

### Error Handling
- Global exception handler with JSON error responses
- Custom exceptions: `FileProcessingException`
- Proper HTTP status codes and error messages

## Domain Entity

**WorkSchedule** - Production work schedule with:
- Date, shift, work center
- Production order, sales order, item
- Product, quantity, time in minutes

## Database

- MySQL database with UUID primary keys
- Separate database from ControlCards application
- Entity uses `BaseEntity` with UUID generation

## Functionalities

1. **Create work schedule** (POST) - Creates new schedule, validates uniqueness
2. **Update work schedule** (PUT) - Updates existing schedule by ID
3. **Delete work schedule** (DELETE) - Removes schedule from database
4. **Get schedules** (GET) - Retrieves schedules with filtering options
5. **Process Excel files** - Automated processing from watch directory
6. **Upsert logic** - Updates existing or creates new schedules based on production order and shift

## Integration

- **Feign Client**: Consumed by ControlCards application
- **Spring Events**: Publishes events for file processing status
- **File System**: Monitors and processes Excel files from watch directory

## Testing

- **Unit Tests**: `WorkScheduleServiceTest`, `GlobalExceptionHandlerTest` (с Mockito)
- **Integration Tests**: `WorkScheduleRepositoryIntegrationTest` (с `@DataJpaTest` и H2)
- **API Tests**: `WorkScheduleControllerApiTest` (с `@WebMvcTest` и MockMvc)
- **Test Coverage**: 80%+ line coverage (надхвърля изискването)
- **Total Tests**: 40+ теста, всички минават успешно

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
