# Stage 1: Build the Angular application
FROM node:20-alpine AS builder

WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build --  --configuration production

# Stage 2: Serve with Nginx
FROM nginx:alpine

# Copy Nginx configuration
COPY nginx.conf /etc/nginx/nginx.conf

# Copy built application from builder stage
COPY --from=builder /app/dist/fe/browser /usr/share/nginx/html

# Expose port
ARG PORT=80
EXPOSE ${PORT}

ENTRYPOINT ["nginx", "-g", "daemon off;"]
