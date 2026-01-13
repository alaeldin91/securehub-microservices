# Multi-stage build for Angular
FROM node:20-alpine AS builder

# Set working directory
WORKDIR /app

# Copy package files
COPY package*.json ./

# Install dependencies
RUN npm install --legacy-peer-deps

# Copy source code
COPY . .

# Build for local development (no strict budgets)
RUN npm run build:dev

# Production stage with Nginx
FROM nginx:alpine

# Install wget for health checks
RUN apk --no-cache add wget

# Copy custom nginx configuration
COPY nginx.conf /etc/nginx/nginx.conf

# Copy built application (Angular 17+ outputs to browser subdirectory)
COPY --from=builder /app/dist/securehub-dashboard/browser /usr/share/nginx/html

# Create non-root user for nginx
RUN addgroup -g 1001 -S nginxgroup && \
    adduser -u 1001 -S nginxuser -G nginxgroup && \
    chown -R nginxuser:nginxgroup /usr/share/nginx/html && \
    chown -R nginxuser:nginxgroup /var/cache/nginx && \
    chown -R nginxuser:nginxgroup /var/log/nginx && \
    chown -R nginxuser:nginxgroup /etc/nginx/conf.d && \
    touch /tmp/nginx.pid && \
    chown nginxuser:nginxgroup /tmp/nginx.pid && \
    mkdir -p /run && \
    chown -R nginxuser:nginxgroup /run

# Create required directories and set permissions
RUN mkdir -p /var/cache/nginx/client_temp && \
    mkdir -p /var/cache/nginx/proxy_temp && \
    mkdir -p /var/cache/nginx/fastcgi_temp && \
    mkdir -p /var/cache/nginx/uwsgi_temp && \
    mkdir -p /var/cache/nginx/scgi_temp && \
    chown -R nginxuser:nginxgroup /var/cache/nginx

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:4200 || exit 1

# Expose port
EXPOSE 4200

# Switch to non-root user
USER nginxuser

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
