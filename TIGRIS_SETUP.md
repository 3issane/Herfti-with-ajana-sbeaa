# Tigris S3 Integration Setup

## Overview

Your Herfti LMS application now supports Tigris S3 cloud storage for course materials and thumbnails. This replaces the previous local file path storage with cloud-based URLs.

## Configuration Steps

### 1. Tigris Account Setup

1. Sign up for a Tigris account at https://console.tigris.dev/
2. Create a new bucket for your application
3. Generate your access credentials (Access Key ID and Secret Access Key)

### 2. Backend Configuration

Update the following properties in `backend/src/main/resources/application.properties`:

```properties
# Replace these with your actual Tigris credentials
tigris.access-key=YOUR_TIGRIS_ACCESS_KEY
tigris.secret-key=YOUR_TIGRIS_SECRET_KEY
tigris.bucket-name=YOUR_BUCKET_NAME
tigris.region=auto
tigris.endpoint=https://fly.storage.tigris.dev
tigris.public-url=https://fly.storage.tigris.dev
```

### 3. Frontend Configuration

The frontend is configured to work with the backend API endpoints. No additional frontend configuration is needed.

## Features

### Backend Features

- **S3Service**: Handles file uploads, pre-signed URLs, and file deletion
- **UploadController**: REST endpoints for file operations
- **Course Entity**: Updated to use `materialsUrl` and `thumbnailUrl` fields
- **AWS SDK Integration**: Configured for Tigris compatibility

### Frontend Features

- **FileUpload Component**: Drag-and-drop file upload with preview
- **Rich Text Editor**: Tiptap-based editor for course descriptions
- **Upload Service**: Handles file uploads and API communication
- **Progress Indicators**: Shows upload and submission progress

## API Endpoints

### File Upload Endpoints

- `POST /api/upload/file` - Direct file upload
- `POST /api/upload/thumbnail` - Upload course thumbnail
- `POST /api/upload/materials` - Upload course materials
- `POST /api/upload/presigned-url` - Get pre-signed upload URL
- `DELETE /api/upload/delete` - Delete uploaded file

### Course Endpoints

- `POST /api/courses` - Create course (now accepts materialsUrl and thumbnailUrl)
- `GET /api/courses` - List courses
- `GET /api/courses/{id}` - Get course details

## File Upload Limits

- **Thumbnails**: 5MB max, images only (.jpg, .png, .gif, etc.)
- **Materials**: 50MB max, documents and archives (.pdf, .doc, .docx, .zip, .rar)

## Database Changes

The `Course` entity now uses:

- `materialsUrl` (String) - S3 URL for course materials
- `thumbnailUrl` (String) - S3 URL for course thumbnail

Previous fields (`materialsPath`, `thumbnailPath`) have been removed.

## Testing

1. Start the backend server: `mvn spring-boot:run`
2. Start the frontend: `npm run dev`
3. Navigate to the course creation page
4. Upload files using the new file upload components
5. Verify files are uploaded to your Tigris bucket

## Troubleshooting

### Common Issues

1. **Authentication Error**: Verify your Tigris credentials in application.properties
2. **Bucket Not Found**: Ensure your bucket name is correct and the bucket exists
3. **CORS Issues**: Check that your Tigris bucket allows CORS requests from your frontend domain
4. **File Size Limits**: Ensure uploaded files don't exceed the configured limits

### Logs

Check the backend logs for detailed error messages:

```bash
tail -f logs/spring.log
```

## Security Notes

- Never commit actual credentials to version control
- Use environment variables for production deployments
- Consider implementing additional file type validation
- Monitor your Tigris usage to avoid unexpected costs

## Next Steps

1. Configure your Tigris credentials
2. Test file uploads in development
3. Set up environment-specific configurations for production
4. Consider implementing additional features like file compression or image optimization
