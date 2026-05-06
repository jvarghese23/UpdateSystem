# ===== Stage 1: Build =====
FROM node:20 AS build
WORKDIR /app

# Install dependencies
COPY package*.json ./
RUN npm ci

# Copy source and build
COPY . .
RUN npm run build

# ===== Stage 2: Runtime =====
FROM nginx:alpine

# Remove default nginx content
RUN rm -rf /usr/share/nginx/html/*

# ✅ Copy the correct build output
COPY --from=build /app/dist/ /usr/share/nginx/html/

EXPOSE 80
