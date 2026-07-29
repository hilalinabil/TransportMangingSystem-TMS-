# ==========================================
# STAGE 1: Build Environment
# ==========================================
FROM node:20-alpine AS builder

WORKDIR /app


COPY package*.json ./


RUN npm ci --legacy-peer-deps || npm install --legacy-peer-deps


COPY . .


RUN npm run build

# ==========================================
# STAGE 2: Production Nginx Runtime Environment
# ==========================================
FROM nginx:alpine


RUN rm -rf /usr/share/nginx/html/*


COPY nginx.conf /etc/nginx/conf.d/default.conf


COPY --from=builder /app/dist /usr/share/nginx/html


EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
