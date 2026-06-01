# Use the official R-base container image
FROM r-base:4.3.0

# Install Node.js runtime and clean cache
RUN apt-get update && apt-get install -y \
    curl \
    gnupg \
    && curl -fsSL https://deb.nodesource.com/setup_18.x | bash - \
    && apt-get install -y nodejs \
    && rm -rf /var/lib/apt/lists/*

# Set backend application workspace
WORKDIR /usr/src/app

# Copy system scripts and packages
COPY package.json ./
RUN npm install --only=production

# Copy remaining code files
COPY server.js run_r_script.R ./

# Set environment variables for production execution
ENV PORT=8080
ENV NODE_ENV=production

# Prune privileges to safer system user if preferred
# EXPOSE communication ports
EXPOSE 8080

CMD ["node", "server.js"]
