/**
 * StatMaster AI - Secure R Code Sandbox REST API Daemon (Option A)
 * Built to demonstrate the remote execution sandbox approach.
 */
const express = require('express');
const bodyParser = require('body-parser');
const { spawn } = require('child_process');
const fs = require('fs');
const path = require('path');

const app = express();
app.use(bodyParser.json());

// List of banned tokens to prevent system breaches and file injections
const MALICIOUS_KEYWORDS = [
    'system(', 'system2(', 'shell(', 'pipe(', 'normalizePath',
    'dyn.load', 'file.remove', 'unlink', 'writeLines', 'file.create',
    'download.file', 'install.packages', 'library(tcltk)', 'edit('
];

app.post('/execute', (req, res) => {
    const rawCode = req.body.code || '';

    // 1. Sanitize input parameters
    for (const token of MALICIOUS_KEYWORDS) {
        if (rawCode.includes(token)) {
            return res.status(400).json({
                success: false,
                consoleText: `Security Exception: Command "${token}" is blacklisted for remote execution integrity.`,
                errorCode: 'SECURITY_VIOLATION'
            });
        }
    }

    // 2. Write code payload to temporary isolated file
    const tempFileId = `script_${Date.now()}_${Math.random().toString(36).slice(2, 7)}.R`;
    const tempPath = path.join('/tmp', tempFileId);

    // Establish default variables like the custom vector inside R session context
    const preambleCode = `
# StatMaster Sandbox Default Variable Attachments
x <- c(12.5, 14.2, 11.8, 15.6, 9.4, 18.2, 13.1, 16.5, 12.0, 14.7)
options(width=80)
`;

    const completedSource = preambleCode + "\n" + rawCode;

    fs.writeFile(tempPath, completedSource, (err) => {
        if (err) {
            return res.status(500).json({ success: false, consoleText: 'Internal file server write error.' });
        }

        let consoleOutput = '';
        let wasTerminated = false;

        // 3. Spawn sandboxed R child process
        // --vanilla prevents saving workspaces or loading system configurations
        const rProcess = spawn('Rscript', ['--vanilla', tempPath]);

        // Establish 5000 milliseconds Timeout safeguard
        const watchdogTracker = setTimeout(() => {
            wasTerminated = true;
            rProcess.kill('SIGKILL');
        }, 5000);

        rProcess.stdout.on('data', (data) => {
            consoleOutput += data.toString();
        });

        rProcess.stderr.on('data', (data) => {
            consoleOutput += data.toString();
        });

        rProcess.on('close', (statusCode) => {
            clearTimeout(watchdogTracker);

            // Clean up temporary script files immediately
            fs.unlink(tempPath, () => {});

            if (wasTerminated) {
                return res.status(408).json({
                    success: false,
                    consoleText: 'Execution Timeout: R-script exceeded the secure 5.0 seconds sandbox budget quota.',
                    errorCode: 'TIMEOUT'
                });
            }

            res.set('Content-Type', 'application/json');
            res.send(JSON.stringify({
                success: statusCode === 0,
                consoleText: consoleOutput,
                errorCode: statusCode === 0 ? null : `EXIT_CODE_${statusCode}`
            }));
        });
    });
});

const PORT = process.env.PORT || 8080;
app.listen(PORT, () => {
    console.log(`StatMaster AI Sandbox backend active on port ${PORT}`);
});
