# AgentHub - AI Agent 项目成果管理平台

## 项目结构
```
agenthub/
├── frontend/          # Vue3 前端项目
└── backend/           # Spring Boot 后端项目
```

## 技术栈
- 前端：Vue3 + Vite + Vue Router + Pinia + Axios + Element Plus
- 后端：Spring Boot 3 + MyBatis-Plus + MySQL + Lombok

## 快速启动

### 后端
```bash
cd backend
# 修改 src/main/resources/application.yml 中的数据库配置
mvn spring-boot:run
# 服务启动在 http://localhost:8080
```

### 前端
```bash
cd frontend
npm install
npm run dev
# 服务启动在 http://localhost:5173
```
