# secure_run_r_script.R
# This script is called by the Node.js server. Let's parse arguments and execute safely.
args <- commandArgs(trailingOnly = TRUE)
if (length(args) == 0) {
    stop("No R code supplied; script execution aborted.")
}

# Read code content from argument or file
code_content <- args[1]

# Set up PNG graphic export device automatically to catch plot outputs
plot_output_path <- "/tmp/r_output_plot.png"
png(filename = plot_output_path, width = 800, height = 600, res = 100)

# Execute the code content inside structured safe block
tryCatch({
    # Evaluate code
    eval(parse(text = code_content))
}, error = function(e) {
    cat("Execution Error:\n", e$message, "\n")
})

# Close graphical device to flush visual plot output
dev.off()
