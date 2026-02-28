# Frontend Dockerfile - 优化构建速度
FROM node:20-alpine AS build
WORKDIR /app
# 首先复制 package.json 并安装依赖（这一层会被缓存）
COPY package*.json ./
RUN npm ci --prefer-offline
# 然后复制源代码并构建（只有源代码变化时才会重新执行）
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
