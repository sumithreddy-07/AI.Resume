# ResumeAI - AI-Based Resume Shortlisting System

A comprehensive AI-powered resume shortlisting system built with React + TypeScript + Tailwind CSS frontend and Java Spring Boot backend. The system automatically parses resumes, scores them against job descriptions using NLP, and provides automated email notifications.

## Features

### Core Functionality
- **Resume Upload & Parsing**: Support for PDF, DOC, DOCX, and TXT files using Apache POI
- **AI-Powered Scoring**: Uses Stanford NLP for intelligent resume analysis and scoring
- **Job Posting Management**: Create, edit, and manage job postings with detailed requirements
- **Automated Email Notifications**: Send acceptance, rejection, and shortlist emails automatically
- **Advanced Search & Filtering**: Search resumes and jobs with multiple criteria
- **Dashboard Analytics**: Comprehensive statistics and insights

### Technical Features
- **Modern UI/UX**: Beautiful, responsive interface built with Tailwind CSS
- **TypeScript**: Full type safety and better development experience
- **Real-time Processing**: Asynchronous resume processing with status updates
- **Database Integration**: MySQL database with JPA/Hibernate ORM
- **File Management**: Secure file upload and storage system
- **Email Integration**: SMTP-based email notifications

## Tech Stack

### Frontend
- **React 18** with TypeScript
- **Tailwind CSS** for styling
- **React Router** for navigation
- **Axios** for API communication
- **React Dropzone** for file uploads
- **React Hot Toast** for notifications
- **Lucide React** for icons

### Backend
- **Java 11** with Spring Boot 2.7
- **Apache POI** for document parsing
- **Stanford NLP** for natural language processing
- **MySQL** database
- **JPA/Hibernate** for ORM
- **Spring Mail** for email functionality
- **Maven** for dependency management

## Prerequisites

- **Java 11** or higher
- **Node.js 16** or higher
- **MySQL 8.0** or higher
- **Maven 3.6** or higher

## Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd resume-shortlisting-system
```

### 2. Backend Setup

#### Database Configuration
1. Create a MySQL database:
```sql
CREATE DATABASE resume_shortlisting;
```

2. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

#### Email Configuration
Update email settings in `src/main/resources/application.properties`:
```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

#### Build and Run Backend
```bash
# Navigate to backend directory (if separate)
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 3. Frontend Setup

#### Install Dependencies
```bash
# Navigate to frontend directory (if separate)
cd frontend

# Install dependencies
npm install
```

#### Start Development Server
```bash
npm start
```

The frontend will start on `http://localhost:3000`

## Project Structure

```
resume-shortlisting-system/
├── src/
│   ├── main/
│   │   ├── java/com/resumeshortlisting/
│   │   │   ├── entity/           # JPA entities
│   │   │   ├── repository/       # Data access layer
│   │   │   ├── service/          # Business logic
│   │   │   ├── controller/       # REST controllers
│   │   │   └── util/             # Utility classes
│   │   └── resources/
│   │       └── application.properties
│   └── test/                     # Unit tests
├── public/                       # Static assets
├── src/                          # React source code
│   ├── components/               # Reusable components
│   ├── pages/                    # Page components
│   ├── services/                 # API services
│   ├── types/                    # TypeScript interfaces
│   └── utils/                    # Utility functions
├── package.json
├── pom.xml
└── README.md
```

## API Endpoints

### Job Postings
- `GET /api/jobs` - Get all job postings
- `GET /api/jobs/{id}` - Get job by ID
- `POST /api/jobs` - Create new job posting
- `PUT /api/jobs/{id}` - Update job posting
- `DELETE /api/jobs/{id}` - Delete job posting
- `GET /api/jobs/search?keyword={keyword}` - Search jobs

### Resumes
- `GET /api/resumes` - Get all resumes
- `GET /api/resumes/{id}` - Get resume by ID
- `POST /api/resumes/upload` - Upload new resume
- `POST /api/resumes/{id}/score` - Score resume against job
- `PUT /api/resumes/{id}/status` - Update resume status
- `DELETE /api/resumes/{id}` - Delete resume
- `GET /api/jobs/{jobId}/resumes` - Get resumes for specific job

### Dashboard
- `GET /api/dashboard/stats` - Get dashboard statistics

### Email
- `POST /api/emails/acceptance/{resumeId}` - Send acceptance email
- `POST /api/emails/rejection/{resumeId}` - Send rejection email
- `POST /api/emails/shortlist/{resumeId}` - Send shortlist email

## Usage Guide

### 1. Create a Job Posting
1. Navigate to "Create Job" from the dashboard
2. Fill in job details including title, company, description
3. Add required and preferred skills
4. Set experience requirements and education level
5. Add relevant keywords
6. Save the job posting

### 2. Upload Resumes
1. Go to "Upload Resume" page
2. Drag and drop or select resume file (PDF, DOC, DOCX, TXT)
3. Enter candidate name and email
4. Optionally select a specific job posting
5. Submit for processing

### 3. Review and Score Resumes
1. View resumes in the "Resumes" section
2. Filter by status or search by name/email
3. Click on individual resumes to view details
4. Use the scoring system to evaluate candidates
5. Update status (Accept, Reject, Shortlist)

### 4. Send Email Notifications
1. From resume details, use email action buttons
2. System automatically sends appropriate emails
3. Track email status in the dashboard

## Configuration

### Resume Scoring Weights
Adjust scoring weights in `application.properties`:
```properties
resume.scoring.skills.weight=0.4
resume.scoring.experience.weight=0.3
resume.scoring.education.weight=0.2
resume.scoring.keywords.weight=0.1
resume.scoring.threshold=70.0
```

### File Upload Settings
```properties
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
file.upload.path=./uploads/
file.temp.path=./temp/
```

## Development

### Running Tests
```bash
# Backend tests
mvn test

# Frontend tests
npm test
```

### Building for Production
```bash
# Backend
mvn clean package

# Frontend
npm run build
```

## Deployment

### Backend Deployment
1. Build the JAR file: `mvn clean package`
2. Deploy the JAR to your server
3. Configure environment variables for database and email
4. Run: `java -jar resume-shortlisting-system.jar`

### Frontend Deployment
1. Build the production bundle: `npm run build`
2. Deploy the `build` folder to your web server
3. Configure API endpoint in environment variables

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions, please open an issue in the repository or contact the development team.

## Acknowledgments

- Stanford NLP for natural language processing capabilities
- Apache POI for document parsing
- Spring Boot community for the excellent framework
- React and Tailwind CSS communities for the frontend tools
