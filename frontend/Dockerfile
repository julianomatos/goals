# ---------- Stage 1: Build ----------
FROM node:20-alpine AS build

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build -- --configuration production

# ---------- Stage 2: Runtime ----------
FROM nginx:alpine

# Remove config padrão e adiciona a nossa (com fallback de rota para SPA)
RUN rm /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Ajuste o caminho abaixo conforme o outputPath do angular.json
# (geralmente dist/<nome-do-projeto>/browser no Angular 17+, ou dist/<nome-do-projeto> em versões anteriores)
COPY --from=build /app/dist/metas-financeiras-frontend/browser /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
