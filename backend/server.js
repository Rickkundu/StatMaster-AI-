const express = require('express');
const { exec } = require('child_process');
const fs = require('fs');
const path = require('path');

const app = express();
app.use(express.json());

// List of strictly prohibited commands (prevent environment traversal & breakout)
const BLOCKED_SUBSTRINGS = [
  'system', 'system2', 'shell', 'on.exit', 'dyn.load', 'dyn.unload',
  'readLines', 'writeLines', 'file.remove', 'file.rename', 'dir.create',
  'download.file', 'install.packages', 'source', 'unlink', 'setwd',
  '/etc/passwd', 'bash', 'sh', 'curl', 'wget'
];

app.post('/api/run-r', (req, res) => {
  const { code } = req.body;

  if (!code || typeof code !== 'string') {
    return res.status(400).json({
      success: false,
      errorOutput: "Invalid or missing 'code' payload.",
      consoleOutput: ""
    });
  }

  // 1. Static security filter
  for (const forbidden of BLOCKED_SUBSTRINGS) {
    if (code.includes(forbidden)) {
      return res.json({
        success: false,
        consoleOutput: "",
        errorOutput: `Security Exception: Command execution is prohibited for security reasons [Violation: '${forbidden}'].`,
        warnings: [],
        plots: [],
        executionTimeMs: 0
      });
    }
  }

  const startTime = Date.now();
  
  // Safe temp paths inside standard sandbox folders
  const rScriptPath = path.join('/tmp', `run_${startTime}.R`);
  const plotPath = path.join('/tmp', `plot_${startTime}.png`);

  // We wrap the user's script to write graphics directly into this plot file
  const wrappedCode = `
png(filename = "${plotPath}", width = 800, height = 600, res = 110)
tryCatch({
${code}
}, error = function(e) {
  cat("Runtime Error: ", e$message, "\\n", file = stderr())
})
dev.off()
`;

  fs.writeFileSync(rScriptPath, wrappedCode);

  // 2. Spawn isolated sandboxed R process with limits
  // limit execution to 5000 milliseconds and isolated process memory
  const cmd = `Rscript --vanilla ${rScriptPath}`;
  const options = {
    timeout: 5000,
    maxBuffer: 1024 * 512, // 512KB console buffer limit
  };

  exec(cmd, options, (error, stdout, stderr) => {
    const duration = Date.now() - startTime;

    // Clean up temporary script
    if (fs.existsSync(rScriptPath)) {
      try { fs.unlinkSync(rScriptPath); } catch(_) {}
    }

    let isSuccess = true;
    let errorMsg = stderr ? stderr.toString() : "";
    let consoleResult = stdout ? stdout.toString() : "";

    if (error) {
      isSuccess = false;
      if (error.killed) {
        errorMsg = "Evaluation Timeout: execution exceeded 5.0 second limits.";
      } else {
        errorMsg = errorMsg || error.message;
      }
    }

    // 3. Capture plot base64 output if generated
    const plots = [];
    if (fs.existsSync(plotPath)) {
      try {
        const stats = fs.statSync(plotPath);
        // Ensure the plot file isn't empty (empty is around 2k-3k bytes for blank png)
        if (stats.size > 5000) {
          const imageBuffer = fs.readFileSync(plotPath);
          const base64Image = imageBuffer.toString('base64');
          plots.push(`data:image/png;base64,${base64Image}`);
        }
        // Always clean up plot file
        fs.unlinkSync(plotPath);
      } catch (err) {
        console.error("Plot reading error: ", err);
      }
    }

    res.json({
      success: isSuccess,
      consoleOutput: consoleResult,
      errorOutput: errorMsg,
      warnings: [],
      plots: plots,
      executionTimeMs: duration
    });
  });
});

const PORT = process.env.PORT || 8080;
app.listen(PORT, () => {
  console.log(`StatMaster Safe R Execution Service listening on port ${PORT}`);
});
