# Dynamic Kanban Board

A smart Kanban board application that automatically adjusts task positions based on real-time progress, deadlines, priorities, and workload distribution. Features real-time collaboration, intelligent task management, and comprehensive analytics.

## Features

- **Dynamic Auto-Adjustment**: Tasks automatically move between columns based on progress percentage
- **Real-time Collaboration**: Multiple users can work simultaneously with WebSocket updates
- **Intelligent Task Management**: 
  - Progress-based column movement (0-25%: To Do, 26-50%: In Progress, 51-75%: Review, 76-100%: Done)
  - Deadline awareness with automatic priority escalation
  - Workload balancing suggestions
- **Drag & Drop**: Smooth drag-and-drop interface for task management
- **User Authentication**: JWT-based authentication system
- **Analytics Dashboard**: Track board metrics and team performance

## Technology Stack

### Backend
- Spring Boot 3.2.0
- Java 17
- PostgreSQL
- Spring Security (JWT)
- WebSocket for real-time updates
- Maven

### Frontend
- React 18
- TypeScript
- Vite
- @dnd-kit for drag-and-drop
- Tailwind CSS
- Axios for API calls
- React Query for state management

## Project Structure

```
dynamic-kanban-board/
├── backend/          # Spring Boot backend
├── frontend/          # React frontend
├── README.md
└── docker-compose.yml
```

## Getting Started

### Prerequisites
- Java 17+
- Node.js 18+
- PostgreSQL 15+
- Maven 3.9+

### Backend Setup

1. Navigate to backend directory:
```bash
cd backend
```

2. Update `application.properties` with your PostgreSQL credentials:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/kanban_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. Run the application:
```bash
mvn spring-boot:run
```

Backend will run on `http://localhost:8080`

### Frontend Setup

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start development server:
```bash
npm run dev
```

Frontend will run on `http://localhost:3000`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### Boards
- `GET /api/boards` - Get all boards
- `POST /api/boards` - Create board
- `GET /api/boards/{id}` - Get board by ID
- `PUT /api/boards/{id}` - Update board
- `DELETE /api/boards/{id}` - Delete board

### Tasks
- `GET /api/tasks/column/{columnId}` - Get tasks by column
- `POST /api/tasks` - Create task
- `PUT /api/tasks/{id}` - Update task
- `PUT /api/tasks/{id}/move` - Move task to different column
- `PUT /api/tasks/{id}/progress` - Update task progress
- `DELETE /api/tasks/{id}` - Delete task

## Auto-Adjustment Logic

The system automatically adjusts tasks based on:

1. **Progress Thresholds**:
   - 0-25%: Backlog/To Do
   - 26-50%: In Progress
   - 51-75%: Review
   - 76-100%: Done

2. **Deadline Priority**:
   - Tasks due within 24h: Highlighted and moved to top
   - Overdue tasks: Auto-prioritized as URGENT

3. **Scheduled Checks**: Auto-adjustment runs every 5 minutes

## Development

### Backend
- Main application: `DynamicKanbanApplication.java`
- Models: `com.kanban.model.*`
- Controllers: `com.kanban.controller.*`
- Services: `com.kanban.service.*`

### Frontend
- Main app: `src/App.tsx`
- Components: `src/components/*`
- Services: `src/services/*`
- Types: `src/types/*`

## License

MIT License

