# Builder stage 
FROM node:22-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .

# Final stage

FROM gcr.io/distroless/nodejs22-debian12
WORKDIR /app
COPY --from=builder /app .
EXPOSE 3001
CMD ["src/server.js"]
