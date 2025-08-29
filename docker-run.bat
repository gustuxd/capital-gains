@echo off

REM Build the Docker image
echo Building Capital Gains Docker image...
docker build -t capital-gains .

REM Run the Docker container with interactive stdin
echo Running Capital Gains application...
echo You can now input JSON operations line by line. Press Ctrl+C to exit.
docker run -i --rm capital-gains
