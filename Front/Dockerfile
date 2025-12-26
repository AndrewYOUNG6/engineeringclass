FROM node:18-alpine AS build
WORKDIR /app

# 先复制依赖文件，利用 Docker 缓存层
COPY package.json package-lock.json ./
# 使用 npm ci 而不是 npm install（更快、更可靠，适合生产环境）
RUN npm ci --only=production=false

# 再复制源代码
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]