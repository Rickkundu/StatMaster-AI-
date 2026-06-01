# StatMaster AI: Sandboxed R Workspace Execution Backend

An isolated NodeJS express gateway with an `R-base` core runtime, tailored for executing classical academic statistical scripts via secure sandboxing.

## Core Capabilities
- Evaluates statistical functions on sample vectors.
- Captures chart/histogram graphics as high-resolution PNG outputs automatically.
- Sanitizes script payloads to protect environment variables and network endpoints.
- Constrains run cycles (Max 5.0 seconds evaluation timeout, Max 256MB memory cap).

## Run & Deploy Locally
To build and execute with Docker:

```bash
docker build -t statmaster-r-backend .
docker run -p 8080:8080 statmaster-r-backend
```

## API Specification

### Execute R Script
* **Endpoint:** `POST /api/run-r`
* **Content-Type:** `application/json`

**Payload:**
```json
{
  "code": "x <- c(10, 15, 20)\nmean(x)\nsd(x)\nplot(x)"
}
```

**Response (Success with Console and Plot Output):**
```json
{
  "success": true,
  "consoleOutput": "[1] 15\n[1] 5\n[Graphics Device: Output plot of plot(x)]\n",
  "errorOutput": "",
  "warnings": [],
  "plots": [
    "data:image/png;base64,iVBORw0KGgo..."
  ],
  "executionTimeMs": 182
}
```
